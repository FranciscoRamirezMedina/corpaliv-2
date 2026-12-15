package cl.corpaliv.app.data.remote

import cl.corpaliv.app.data.model.ActualizarPerfil
import cl.corpaliv.app.data.model.CambioEstado
import cl.corpaliv.app.data.model.CambioRol
import cl.corpaliv.app.data.model.CodigoRespuesta
import cl.corpaliv.app.data.model.CrearSolicitud
import cl.corpaliv.app.data.model.CuentaAdmin
import cl.corpaliv.app.data.model.EstadoRespuesta
import cl.corpaliv.app.data.model.FeriadosRespuesta
import cl.corpaliv.app.data.model.MensajeRespuesta
import cl.corpaliv.app.data.model.PerfilCuenta
import cl.corpaliv.app.data.model.Programa
import cl.corpaliv.app.data.model.RegistroCuenta
import cl.corpaliv.app.data.model.RestablecerPassword
import cl.corpaliv.app.data.model.Solicitud
import cl.corpaliv.app.data.model.SolicitudPropia
import cl.corpaliv.app.data.model.SolicitudRecuperacion
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

internal interface ContenidosApi {

    @GET("programas")
    suspend fun programas(): List<Programa>

    @GET("programas/{id}")
    suspend fun detalle(
        @Path("id") id: Int
    ): Programa
}

internal interface VinculacionApi {

    @POST("solicitudes")
    suspend fun crear(
        @Body data: CrearSolicitud,
        @Header("Authorization") auth: String? = null
    ): CodigoRespuesta

    @GET("seguimiento/{codigo}")
    suspend fun estado(
        @Path("codigo") codigo: String
    ): EstadoRespuesta

    @POST("cuentas/registro")
    suspend fun registrar(
        @Body data: RegistroCuenta
    ): PerfilCuenta

    @GET("cuentas/perfil")
    suspend fun perfil(
        @Header("Authorization") auth: String
    ): PerfilCuenta

    @PUT("cuentas/perfil")
    suspend fun actualizarPerfil(
        @Header("Authorization") auth: String,
        @Body data: ActualizarPerfil
    ): PerfilCuenta

    @GET("cuentas/mis-solicitudes")
    suspend fun misSolicitudes(
        @Header("Authorization") auth: String
    ): List<SolicitudPropia>

    @POST("cuentas/recuperar-clave")
    suspend fun solicitarRecuperacion(
        @Body data: SolicitudRecuperacion
    ): MensajeRespuesta

    @POST("cuentas/restablecer-clave")
    suspend fun restablecerPassword(
        @Body data: RestablecerPassword
    ): MensajeRespuesta

    @GET("admin/sesion")
    suspend fun login(
        @Header("Authorization") auth: String
    ): Response<Void>

    @GET("admin/solicitudes")
    suspend fun listar(
        @Header("Authorization") auth: String
    ): List<Solicitud>

    @GET("admin/solicitudes/{id}")
    suspend fun detalle(
        @Header("Authorization") auth: String,
        @Path("id") id: Long
    ): Solicitud

    @PUT("admin/solicitudes/{id}")
    suspend fun actualizar(
        @Header("Authorization") auth: String,
        @Path("id") id: Long,
        @Body data: Map<String, String>
    ): Solicitud

    @DELETE("admin/solicitudes/{id}")
    suspend fun eliminar(
        @Header("Authorization") auth: String,
        @Path("id") id: Long
    )

    @GET("admin/usuarios")
    suspend fun listarUsuarios(
        @Header("Authorization") auth: String
    ): List<CuentaAdmin>

    @PUT("admin/usuarios/{id}/rol")
    suspend fun cambiarRol(
        @Header("Authorization") auth: String,
        @Path("id") id: Long,
        @Body data: CambioRol
    ): CuentaAdmin

    @PUT("admin/usuarios/{id}/estado")
    suspend fun cambiarEstado(
        @Header("Authorization") auth: String,
        @Path("id") id: Long,
        @Body data: CambioEstado
    ): CuentaAdmin
}

internal interface FeriadosApi {

    @GET("feriados.json")
    suspend fun listar(): FeriadosRespuesta
}