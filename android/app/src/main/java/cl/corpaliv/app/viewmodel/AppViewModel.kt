package cl.corpaliv.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.corpaliv.app.data.model.*
import cl.corpaliv.app.data.repository.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

enum class Pantalla {
    INICIO, PROGRAMAS, DETALLE, COLABORAR, CONFIRMACION,
    SEGUIMIENTO, SOBRE, LOGIN, LOGIN_GESTOR, REGISTRO,
    RECUPERAR_CLAVE, RESTABLECER_CLAVE, PERFIL,
    MIS_SOLICITUDES, GESTION, GESTION_DETALLE
}

data class AppState(
    val pantalla: Pantalla = Pantalla.INICIO,
    val programaId: Int = 1,
    val programas: List<Programa> = emptyList(),
    val programaDetalle: Programa? = null,
    val codigo: String = "",
    val consulta: String? = null,
    val solicitudes: List<Solicitud> = emptyList(),
    val misSolicitudes: List<SolicitudPropia> = emptyList(),
    val solicitudCodigo: String = "",
    val gestorAutenticado: Boolean = false,
    val esAdministrador: Boolean = false,
    val usuarioGestion: String = "",
    val cuentasAdmin: List<CuentaAdmin> = emptyList(),
    val cuenta: PerfilCuenta? = null,
    val correoRecuperacion: String = "",
    val mensajeCuenta: String? = null,
    val cargando: Boolean = false,
    val error: String? = null,
    val feriado: Feriado? = null,
    val feriadoError: Boolean = false
)

class AppViewModel(private val repo: AppRepository) : ViewModel() {

    constructor() : this(ApiRepository())

    private var autorizacionGestor: String? = null
    private var autorizacionColaborador: String? = null

    private val _state = MutableStateFlow(AppState())
    val state = _state.asStateFlow()

    val programas: List<Programa>
        get() = _state.value.programas

    private fun <T> ejecutar(
        accion: suspend () -> T,
        mensajeError: (Exception) -> String = {
            "No se pudo completar la operación. Comprueba la conexión."
        },
        alCompletar: (AppState, T) -> AppState
    ) = viewModelScope.launch {
        _state.update { it.copy(cargando = true, error = null) }

        try {
            val resultado = accion()
            _state.update { alCompletar(it, resultado).copy(cargando = false) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _state.update {
                it.copy(cargando = false, error = mensajeError(e))
            }
        }
    }

    private fun errorCuenta(e: Exception): String =
        if (e is HttpException) {
            when (e.code()) {
                400 -> "Revisa los datos ingresados."
                401, 403 -> "Credenciales incorrectas o acceso no autorizado."
                404 -> "No se encontró la cuenta solicitada."
                409 -> "El correo o el nombre de usuario ya está registrado."
                else -> "No se pudo completar la operación."
            }
        } else {
            "No se pudo completar la operación. Comprueba la conexión."
        }

    fun limpiarError() {
        _state.update { it.copy(error = null) }
    }

    fun limpiarMensajeCuenta() {
        _state.update { it.copy(mensajeCuenta = null) }
    }

    fun cargarProgramas() = ejecutar({ repo.programas() }) { state, datos ->
        state.copy(programas = datos)
    }

    fun cargarFeriado() = viewModelScope.launch {
        try {
            _state.update {
                it.copy(feriado = repo.proximoFeriado(), feriadoError = false)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _state.update { it.copy(feriadoError = true) }
        }
    }

    fun ir(pantalla: Pantalla) {
        _state.update {
            it.copy(
                pantalla = pantalla,
                consulta = null,
                error = null,
                mensajeCuenta = null
            )
        }

        when (pantalla) {
            Pantalla.PROGRAMAS ->
                if (programas.isEmpty()) cargarProgramas()

            Pantalla.GESTION -> cargarSolicitudes()
            Pantalla.PERFIL -> cargarPerfil()
            Pantalla.MIS_SOLICITUDES -> cargarMisSolicitudes()
            else -> Unit
        }
    }

    fun detalle(id: Int) = ejecutar({ repo.detalle(id) }) { state, programa ->
        state.copy(
            pantalla = Pantalla.DETALLE,
            programaId = id,
            programaDetalle = programa
        )
    }

    fun enviar(
        nombre: String,
        correo: String,
        telefono: String,
        mensaje: String,
        modalidad: String
    ) {
        val solicitud = CrearSolicitud(
            nombre = nombre,
            correo = correo,
            telefono = telefono,
            mensaje = mensaje,
            modalidad = modalidad
        )
        val auth = autorizacionColaborador

        ejecutar({
            if (auth == null) repo.crear(solicitud)
            else repo.crearConCuenta(solicitud, auth)
        }) { state, codigo ->
            state.copy(pantalla = Pantalla.CONFIRMACION, codigo = codigo)
        }
    }

    fun consultar(codigo: String) = viewModelScope.launch {
        _state.update {
            it.copy(cargando = true, consulta = null, error = null)
        }

        try {
            val estado = repo.estado(codigo)
            _state.update { it.copy(consulta = estado, cargando = false) }
        } catch (e: HttpException) {
            _state.update {
                it.copy(
                    consulta = if (e.code() == 404) "NO_ENCONTRADA" else null,
                    cargando = false,
                    error = when (e.code()) {
                        404 -> null
                        429 -> "Demasiadas consultas. Espera un minuto."
                        else -> "No se pudo consultar el estado."
                    }
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    cargando = false,
                    error = "No se pudo completar la operación. Comprueba la conexión."
                )
            }
        }
    }

    fun entrar(usuario: String, clave: String) = viewModelScope.launch {
        _state.update { it.copy(cargando = true, error = null) }
        val auth = repo.basic(usuario, clave)

        try {
            if (!repo.login(auth)) {
                _state.update {
                    it.copy(cargando = false, error = "Credenciales incorrectas")
                }
                return@launch
            }

            val cuentasAdministrador = try {
                repo.usuariosAdmin(auth)
            } catch (e: HttpException) {
                if (e.code() == 403) null else throw e
            }

            autorizacionGestor = auth
            autorizacionColaborador = null

            _state.update {
                it.copy(
                    pantalla = Pantalla.GESTION,
                    gestorAutenticado = true,
                    esAdministrador = cuentasAdministrador != null,
                    usuarioGestion = usuario.trim(),
                    cuentasAdmin = cuentasAdministrador.orEmpty(),
                    cuenta = null,
                    misSolicitudes = emptyList(),
                    cargando = false
                )
            }

            if (cuentasAdministrador == null) {
                cargarSolicitudes()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _state.update {
                it.copy(cargando = false, error = errorCuenta(e))
            }
        }
    }

    fun entrarColaborador(usuario: String, clave: String) = viewModelScope.launch {
        _state.update { it.copy(cargando = true, error = null) }
        val auth = repo.basic(usuario, clave)

        try {
            val perfil = repo.perfil(auth)

            if (perfil.rol != "COLABORADOR") {
                _state.update {
                    it.copy(
                        cargando = false,
                        error = "Esta cuenta no tiene el rol de colaborador."
                    )
                }
                return@launch
            }

            autorizacionColaborador = auth
            autorizacionGestor = null

            _state.update {
                it.copy(
                    pantalla = Pantalla.PERFIL,
                    cuenta = perfil,
                    gestorAutenticado = false,
                    esAdministrador = false,
                    usuarioGestion = "",
                    cuentasAdmin = emptyList(),
                    solicitudes = emptyList(),
                    cargando = false,
                    mensajeCuenta = "Sesión iniciada."
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _state.update {
                it.copy(cargando = false, error = errorCuenta(e))
            }
        }
    }

    fun registrarCuenta(
        nombreCompleto: String,
        correo: String,
        nombreUsuario: String,
        password: String
    ) = ejecutar(
        accion = {
            repo.registrar(
                RegistroCuenta(nombreCompleto, correo, nombreUsuario, password)
            )
        },
        mensajeError = ::errorCuenta
    ) { state, _ ->
        state.copy(
            pantalla = Pantalla.LOGIN,
            cuenta = null,
            mensajeCuenta = "Cuenta creada. Ahora puedes iniciar sesión."
        )
    }

    fun cargarPerfil() {
        val auth = autorizacionColaborador ?: return
        ejecutar({ repo.perfil(auth) }, ::errorCuenta) { state, perfil ->
            state.copy(cuenta = perfil)
        }
    }

    fun actualizarPerfil(nombreCompleto: String, correo: String) {
        val auth = autorizacionColaborador ?: return
        ejecutar({
            repo.actualizarPerfil(auth, ActualizarPerfil(nombreCompleto, correo))
        }, ::errorCuenta) { state, perfil ->
            state.copy(cuenta = perfil, mensajeCuenta = "Perfil actualizado.")
        }
    }

    fun cargarMisSolicitudes() {
        val auth = autorizacionColaborador ?: return
        ejecutar({ repo.misSolicitudes(auth) }, ::errorCuenta) { state, lista ->
            state.copy(misSolicitudes = lista)
        }
    }

    fun solicitarRecuperacion(correo: String) = ejecutar(
        accion = { repo.solicitarRecuperacion(correo) },
        mensajeError = ::errorCuenta
    ) { state, mensaje ->
        state.copy(
            pantalla = Pantalla.RESTABLECER_CLAVE,
            correoRecuperacion = correo.trim(),
            mensajeCuenta = mensaje
        )
    }

    fun restablecerPassword(
        correo: String,
        token: String,
        nuevaPassword: String
    ) = ejecutar(
        accion = {
            repo.restablecerPassword(
                RestablecerPassword(correo, token, nuevaPassword)
            )
        },
        mensajeError = ::errorCuenta
    ) { state, mensaje ->
        state.copy(
            pantalla = Pantalla.LOGIN,
            mensajeCuenta = mensaje
        )
    }

    fun cargarSolicitudes() {
        val auth = autorizacionGestor ?: return
        ejecutar({ repo.solicitudes(auth) }) { state, lista ->
            state.copy(solicitudes = lista)
        }
    }

    fun cargarUsuariosAdmin() {
        val auth = autorizacionGestor ?: return
        if (!_state.value.esAdministrador) return

        ejecutar({ repo.usuariosAdmin(auth) }, ::errorCuenta) { state, lista ->
            state.copy(cuentasAdmin = lista)
        }
    }

    fun cambiarRolCuenta(id: Long, rol: String) {
        val auth = autorizacionGestor ?: return
        if (!_state.value.esAdministrador) return

        ejecutar({
            repo.cambiarRolAdmin(auth, id, rol)
            repo.usuariosAdmin(auth)
        }, ::errorCuenta) { state, lista ->
            state.copy(
                cuentasAdmin = lista,
                mensajeCuenta = "Rol actualizado."
            )
        }
    }

    fun cambiarEstadoCuenta(id: Long, activo: Boolean) {
        val auth = autorizacionGestor ?: return
        if (!_state.value.esAdministrador) return

        ejecutar({
            repo.cambiarEstadoAdmin(auth, id, activo)
            repo.usuariosAdmin(auth)
        }, ::errorCuenta) { state, lista ->
            state.copy(
                cuentasAdmin = lista,
                mensajeCuenta = "Estado de la cuenta actualizado."
            )
        }
    }

    fun detalleGestion(codigo: String) {
        _state.update {
            it.copy(pantalla = Pantalla.GESTION_DETALLE, solicitudCodigo = codigo)
        }
    }

    fun salir() {
        autorizacionGestor = null
        autorizacionColaborador = null

        _state.update {
            it.copy(
                pantalla = Pantalla.INICIO,
                gestorAutenticado = false,
                esAdministrador = false,
                usuarioGestion = "",
                cuentasAdmin = emptyList(),
                cuenta = null,
                solicitudes = emptyList(),
                misSolicitudes = emptyList(),
                correoRecuperacion = "",
                mensajeCuenta = null,
                error = null
            )
        }
    }

    fun estado(codigo: String, estado: String) {
        actualizar(codigo, mapOf("estado" to estado))
    }

    fun nombre(codigo: String, nombre: String) {
        actualizar(codigo, mapOf("nombre" to nombre))
    }

    private fun actualizar(codigo: String, datos: Map<String, String>) {
        val auth = autorizacionGestor ?: return
        val id = _state.value.solicitudes.find { it.codigo == codigo }?.id ?: return

        ejecutar({
            repo.actualizar(auth, id, datos)
            repo.solicitudes(auth)
        }) { state, lista ->
            state.copy(solicitudes = lista)
        }
    }

    fun eliminar(codigo: String) {
        val auth = autorizacionGestor ?: return
        val id = _state.value.solicitudes.find { it.codigo == codigo }?.id ?: return

        ejecutar({
            repo.eliminar(auth, id)
            repo.solicitudes(auth)
        }) { state, lista ->
            state.copy(solicitudes = lista)
        }
    }
}