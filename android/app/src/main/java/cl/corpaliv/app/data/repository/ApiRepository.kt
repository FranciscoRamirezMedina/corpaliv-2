package cl.corpaliv.app.data.repository

import cl.corpaliv.app.data.model.ActualizarPerfil
import cl.corpaliv.app.data.model.CambioEstado
import cl.corpaliv.app.data.model.CambioRol
import cl.corpaliv.app.data.model.CrearSolicitud
import cl.corpaliv.app.data.model.CuentaAdmin
import cl.corpaliv.app.data.model.Feriado
import cl.corpaliv.app.data.model.PerfilCuenta
import cl.corpaliv.app.data.model.Programa
import cl.corpaliv.app.data.model.RegistroCuenta
import cl.corpaliv.app.data.model.RestablecerPassword
import cl.corpaliv.app.data.model.Solicitud
import cl.corpaliv.app.data.model.SolicitudPropia
import cl.corpaliv.app.data.model.SolicitudRecuperacion
import cl.corpaliv.app.data.remote.ContenidosApi
import cl.corpaliv.app.data.remote.FeriadosApi
import cl.corpaliv.app.data.remote.VinculacionApi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.util.Base64
import java.util.concurrent.TimeUnit

interface AppRepository {

    suspend fun programas(): List<Programa>

    suspend fun detalle(id: Int): Programa

    suspend fun crear(data: CrearSolicitud): String

    suspend fun crearConCuenta(
        data: CrearSolicitud,
        auth: String
    ): String = crear(data)

    suspend fun estado(codigo: String): String

    suspend fun login(auth: String): Boolean

    suspend fun solicitudes(auth: String): List<Solicitud>

    suspend fun actualizar(
        auth: String,
        id: Long,
        data: Map<String, String>
    ): Solicitud

    suspend fun eliminar(auth: String, id: Long)

    suspend fun registrar(data: RegistroCuenta): PerfilCuenta {
        throw UnsupportedOperationException("Registro de cuentas no disponible")
    }

    suspend fun perfil(auth: String): PerfilCuenta {
        throw UnsupportedOperationException("Consulta de perfil no disponible")
    }

    suspend fun actualizarPerfil(
        auth: String,
        data: ActualizarPerfil
    ): PerfilCuenta {
        throw UnsupportedOperationException("Actualización de perfil no disponible")
    }

    suspend fun misSolicitudes(auth: String): List<SolicitudPropia> {
        throw UnsupportedOperationException("Consulta de solicitudes propias no disponible")
    }

    suspend fun solicitarRecuperacion(correo: String): String {
        throw UnsupportedOperationException("Recuperación de contraseña no disponible")
    }

    suspend fun restablecerPassword(data: RestablecerPassword): String {
        throw UnsupportedOperationException("Cambio de contraseña no disponible")
    }

    suspend fun usuariosAdmin(auth: String): List<CuentaAdmin> {
        throw UnsupportedOperationException("Administración de usuarios no disponible")
    }

    suspend fun cambiarRolAdmin(
        auth: String,
        id: Long,
        rol: String
    ): CuentaAdmin {
        throw UnsupportedOperationException("Cambio de rol no disponible")
    }

    suspend fun cambiarEstadoAdmin(
        auth: String,
        id: Long,
        activo: Boolean
    ): CuentaAdmin {
        throw UnsupportedOperationException("Cambio de estado no disponible")
    }

    suspend fun proximoFeriado(): Feriado?

    fun basic(usuario: String, clave: String): String
}

class ApiRepository(
    contenidosUrl: String = "http://10.0.2.2:8081/",
    vinculacionUrl: String = "http://10.0.2.2:8082/",
    feriadosUrl: String = "https://api.roison.cl/",
    private val hoy: () -> LocalDate = { LocalDate.now() }
) : AppRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .callTimeout(12, TimeUnit.SECONDS)
        .build()

    private fun retrofit(url: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(url)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val contenidos = retrofit(contenidosUrl)
        .create(ContenidosApi::class.java)

    private val vinculacion = retrofit(vinculacionUrl)
        .create(VinculacionApi::class.java)

    private val feriados = retrofit(feriadosUrl)
        .create(FeriadosApi::class.java)

    override suspend fun programas(): List<Programa> =
        contenidos.programas()

    override suspend fun detalle(id: Int): Programa =
        contenidos.detalle(id)

    override suspend fun crear(data: CrearSolicitud): String =
        vinculacion.crear(data).codigoSeguimiento

    override suspend fun crearConCuenta(
        data: CrearSolicitud,
        auth: String
    ): String =
        vinculacion.crear(data, auth).codigoSeguimiento

    override suspend fun estado(codigo: String): String =
        vinculacion.estado(codigo).estado

    override suspend fun login(auth: String): Boolean {
        val respuesta = vinculacion.login(auth)

        if (respuesta.code() == 401) {
            return false
        }

        if (!respuesta.isSuccessful) {
            throw retrofit2.HttpException(respuesta)
        }

        return true
    }

    override suspend fun solicitudes(auth: String): List<Solicitud> =
        vinculacion.listar(auth)

    override suspend fun actualizar(
        auth: String,
        id: Long,
        data: Map<String, String>
    ): Solicitud =
        vinculacion.actualizar(auth, id, data)

    override suspend fun eliminar(auth: String, id: Long) {
        vinculacion.eliminar(auth, id)
    }

    override suspend fun registrar(data: RegistroCuenta): PerfilCuenta =
        vinculacion.registrar(data)

    override suspend fun perfil(auth: String): PerfilCuenta =
        vinculacion.perfil(auth)

    override suspend fun actualizarPerfil(
        auth: String,
        data: ActualizarPerfil
    ): PerfilCuenta =
        vinculacion.actualizarPerfil(auth, data)

    override suspend fun misSolicitudes(
        auth: String
    ): List<SolicitudPropia> =
        vinculacion.misSolicitudes(auth)

    override suspend fun solicitarRecuperacion(correo: String): String =
        vinculacion.solicitarRecuperacion(
            SolicitudRecuperacion(correo)
        ).mensaje

    override suspend fun restablecerPassword(
        data: RestablecerPassword
    ): String =
        vinculacion.restablecerPassword(data).mensaje

    override suspend fun usuariosAdmin(
        auth: String
    ): List<CuentaAdmin> =
        vinculacion.listarUsuarios(auth)

    override suspend fun cambiarRolAdmin(
        auth: String,
        id: Long,
        rol: String
    ): CuentaAdmin =
        vinculacion.cambiarRol(auth, id, CambioRol(rol))

    override suspend fun cambiarEstadoAdmin(
        auth: String,
        id: Long,
        activo: Boolean
    ): CuentaAdmin =
        vinculacion.cambiarEstado(auth, id, CambioEstado(activo))

    override suspend fun proximoFeriado(): Feriado? {
        return feriados.listar()
            .data
            .filter { feriado -> feriado.date >= hoy().toString() }
            .minByOrNull { feriado -> feriado.date }
    }

    override fun basic(usuario: String, clave: String): String {
        val credenciales = "$usuario:$clave"
            .toByteArray(StandardCharsets.UTF_8)

        return "Basic " + Base64.getEncoder().encodeToString(credenciales)
    }
}