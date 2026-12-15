package cl.corpaliv.app

import cl.corpaliv.app.data.model.*
import cl.corpaliv.app.data.repository.AppRepository
import cl.corpaliv.app.viewmodel.AppViewModel
import cl.corpaliv.app.viewmodel.Pantalla
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelCuentasTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun preparar() { Dispatchers.setMain(dispatcher) }
    @After fun limpiar() { Dispatchers.resetMain() }

    private fun http(codigo: Int) =
        HttpException(Response.error<String>(codigo, "Error".toResponseBody()))

    private inner class Repositorio : AppRepository {
        var administrador = false
        var rol = "COLABORADOR"
        var error: Exception? = null
        var perfilActual = PerfilCuenta(1, "Ana Pérez", "ana@example.com", "ana", rol)
        var cuentaAdmin = CuentaAdmin(2, "Ana Pérez", "ana@example.com", "ana", "COLABORADOR", true)
        var envioConCuenta = false

        private fun comprobar() { error?.let { throw it } }
        override suspend fun programas(): List<Programa> { comprobar(); return emptyList() }
        override suspend fun detalle(id: Int): Programa { comprobar(); return Programa(id, "Programa", "Resumen", "Detalle", "Educación") }
        override suspend fun crear(data: CrearSolicitud): String { comprobar(); return "publico" }
        override suspend fun crearConCuenta(data: CrearSolicitud, auth: String): String {
            comprobar(); envioConCuenta = true; return "privado"
        }
        override suspend fun estado(codigo: String): String { comprobar(); return "RECIBIDA" }
        override suspend fun login(auth: String): Boolean { comprobar(); return true }
        override suspend fun solicitudes(auth: String): List<Solicitud> { comprobar(); return emptyList() }
        override suspend fun actualizar(auth: String, id: Long, data: Map<String, String>): Solicitud =
            throw UnsupportedOperationException()
        override suspend fun eliminar(auth: String, id: Long) { throw UnsupportedOperationException() }
        override suspend fun proximoFeriado(): Feriado? { comprobar(); return null }
        override fun basic(usuario: String, clave: String) = "Basic prueba"
        override suspend fun registrar(data: RegistroCuenta): PerfilCuenta {
            comprobar(); return perfilActual
        }
        override suspend fun perfil(auth: String): PerfilCuenta {
            comprobar(); return perfilActual.copy(rol = rol)
        }
        override suspend fun actualizarPerfil(auth: String, data: ActualizarPerfil): PerfilCuenta {
            comprobar()
            perfilActual = perfilActual.copy(nombreCompleto = data.nombreCompleto, correo = data.correo)
            return perfilActual
        }
        override suspend fun misSolicitudes(auth: String): List<SolicitudPropia> {
            comprobar()
            return listOf(SolicitudPropia(1, "privado", "Voluntariado", "Mensaje válido", "RECIBIDA", "2026-12-14"))
        }
        override suspend fun solicitarRecuperacion(correo: String): String { comprobar(); return "Correo enviado" }
        override suspend fun restablecerPassword(data: RestablecerPassword): String { comprobar(); return "Clave actualizada" }
        override suspend fun usuariosAdmin(auth: String): List<CuentaAdmin> {
            comprobar()
            if (!administrador) throw http(403)
            return listOf(cuentaAdmin)
        }
        override suspend fun cambiarRolAdmin(auth: String, id: Long, rol: String): CuentaAdmin {
            comprobar(); cuentaAdmin = cuentaAdmin.copy(rol = rol); return cuentaAdmin
        }
        override suspend fun cambiarEstadoAdmin(auth: String, id: Long, activo: Boolean): CuentaAdmin {
            comprobar(); cuentaAdmin = cuentaAdmin.copy(activo = activo); return cuentaAdmin
        }
    }

    @Test fun registroPerfilYEnvioConCuenta() = runTest(dispatcher) {
        val repo = Repositorio()
        val vm = AppViewModel(repo)
        vm.registrarCuenta("Ana Pérez", "ana@example.com", "ana", "Clave123!")
        advanceUntilIdle()
        assertEquals(Pantalla.LOGIN, vm.state.value.pantalla)
        assertNotNull(vm.state.value.mensajeCuenta)
        vm.entrarColaborador("ana", "Clave123!")
        advanceUntilIdle()
        assertEquals(Pantalla.PERFIL, vm.state.value.pantalla)
        assertEquals("ana", vm.state.value.cuenta?.nombreUsuario)
        vm.actualizarPerfil("Ana López", "ana@example.com")
        advanceUntilIdle()
        assertEquals("Ana López", vm.state.value.cuenta?.nombreCompleto)
        vm.ir(Pantalla.MIS_SOLICITUDES)
        advanceUntilIdle()
        assertEquals("privado", vm.state.value.misSolicitudes.single().codigoSeguimiento)
        vm.enviar("Ana", "ana@example.com", "", "Mensaje válido", "Voluntariado")
        advanceUntilIdle()
        assertTrue(repo.envioConCuenta)
        assertEquals("privado", vm.state.value.codigo)
        vm.salir()
        assertNull(vm.state.value.cuenta)
        assertTrue(vm.state.value.misSolicitudes.isEmpty())
    }

    @Test fun recuperacionYErroresDeCuenta() = runTest(dispatcher) {
        val repo = Repositorio()
        val vm = AppViewModel(repo)
        vm.solicitarRecuperacion("ana@example.com")
        advanceUntilIdle()
        assertEquals(Pantalla.RESTABLECER_CLAVE, vm.state.value.pantalla)
        vm.restablecerPassword("ana@example.com", "token", "NuevaClave123!")
        advanceUntilIdle()
        assertEquals(Pantalla.LOGIN, vm.state.value.pantalla)
        assertEquals("Clave actualizada", vm.state.value.mensajeCuenta)
        repo.error = http(409)
        vm.registrarCuenta("Ana", "ana@example.com", "ana", "Clave123!")
        advanceUntilIdle()
        assertTrue(vm.state.value.error!!.contains("registrado"))
        repo.error = http(401)
        vm.entrarColaborador("ana", "incorrecta")
        advanceUntilIdle()
        assertTrue(vm.state.value.error!!.contains("Credenciales"))
    }

    @Test fun colaboradorSinRolCorrectoNoAccede() = runTest(dispatcher) {
        val repo = Repositorio().apply { rol = "GESTOR" }
        val vm = AppViewModel(repo)
        vm.entrarColaborador("gestor", "clave")
        advanceUntilIdle()
        assertNull(vm.state.value.cuenta)
        assertTrue(vm.state.value.error!!.contains("rol de colaborador"))
    }

    @Test fun administradorActualizaCuentas() = runTest(dispatcher) {
        val repo = Repositorio().apply { administrador = true }
        val vm = AppViewModel(repo)
        vm.entrar("admin", "clave")
        advanceUntilIdle()
        assertTrue(vm.state.value.esAdministrador)
        assertEquals(1, vm.state.value.cuentasAdmin.size)
        vm.cambiarRolCuenta(2, "GESTOR")
        advanceUntilIdle()
        assertEquals("GESTOR", vm.state.value.cuentasAdmin.single().rol)
        vm.cambiarEstadoCuenta(2, false)
        advanceUntilIdle()
        assertFalse(vm.state.value.cuentasAdmin.single().activo)
        vm.salir()
        assertFalse(vm.state.value.esAdministrador)
        assertTrue(vm.state.value.cuentasAdmin.isEmpty())
    }

    @Test fun gestorNoAdminNoModificaCuentas() = runTest(dispatcher) {
        val repo = Repositorio()
        val vm = AppViewModel(repo)
        vm.entrar("gestor", "clave")
        advanceUntilIdle()
        assertTrue(vm.state.value.gestorAutenticado)
        assertFalse(vm.state.value.esAdministrador)
        vm.cambiarRolCuenta(2, "GESTOR")
        vm.cambiarEstadoCuenta(2, false)
        vm.cargarUsuariosAdmin()
        advanceUntilIdle()
        assertEquals("COLABORADOR", repo.cuentaAdmin.rol)
        assertTrue(repo.cuentaAdmin.activo)
    }
}