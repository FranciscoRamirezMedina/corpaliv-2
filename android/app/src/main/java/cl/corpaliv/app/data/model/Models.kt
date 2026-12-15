package cl.corpaliv.app.data.model

data class Programa(
    val id: Int,
    val nombre: String,
    val resumen: String,
    val descripcion: String,
    val categoria: String
)

data class Solicitud(
    val id: Long,
    val codigoSeguimiento: String,
    val nombre: String,
    val correo: String,
    val telefono: String?,
    val mensaje: String,
    val modalidad: String,
    val estado: String
) {
    val codigo: String
        get() = codigoSeguimiento
}

data class CrearSolicitud(
    val nombre: String,
    val correo: String,
    val telefono: String,
    val mensaje: String,
    val modalidad: String,
    val aceptaPrivacidad: Boolean = true
)

data class CodigoRespuesta(
    val codigoSeguimiento: String
)

data class EstadoRespuesta(
    val estado: String
)

data class Feriado(
    val date: String,
    val title: String
)

data class FeriadosRespuesta(
    val data: List<Feriado>
)

data class RegistroCuenta(
    val nombreCompleto: String,
    val correo: String,
    val nombreUsuario: String,
    val password: String
)

data class ActualizarPerfil(
    val nombreCompleto: String,
    val correo: String
)

data class PerfilCuenta(
    val id: Long,
    val nombreCompleto: String,
    val correo: String,
    val nombreUsuario: String,
    val rol: String
)

data class SolicitudRecuperacion(
    val correo: String
)

data class RestablecerPassword(
    val correo: String,
    val token: String,
    val nuevaPassword: String
)

data class MensajeRespuesta(
    val mensaje: String
)

data class SolicitudPropia(
    val id: Long,
    val codigoSeguimiento: String,
    val modalidad: String,
    val mensaje: String,
    val estado: String,
    val fechaCreacion: String
)

data class CuentaAdmin(
    val id: Long,
    val nombreCompleto: String,
    val correo: String,
    val nombreUsuario: String,
    val rol: String,
    val activo: Boolean
)

data class CambioRol(
    val rol: String
)

data class CambioEstado(
    val activo: Boolean
)