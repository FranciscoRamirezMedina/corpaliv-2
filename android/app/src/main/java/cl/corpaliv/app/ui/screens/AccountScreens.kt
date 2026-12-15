package cl.corpaliv.app.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import cl.corpaliv.app.viewmodel.CuentaValidator
import cl.corpaliv.app.viewmodel.AppState
import cl.corpaliv.app.viewmodel.AppViewModel
import cl.corpaliv.app.viewmodel.Pantalla

@Composable
internal fun AccesoCuenta(vm: AppViewModel) {
    var usuario by rememberSaveable { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }

    Heading("Acceso a mi cuenta", "Ingresa tus datos para continuar.")
    Campo(usuario, "Nombre de usuario", error = if (usuario.isNotEmpty() && !CuentaValidator.usuario(usuario)) "Usa entre 3 y 60 caracteres" else null) { usuario = it }
    Campo(clave, "Contraseña", password = true) { clave = it }

    PrimaryButton("Ingresar", usuario.isNotBlank() && clave.isNotBlank()) {
        vm.entrarColaborador(usuario.trim(), clave)
    }

    Enlace("Crear una cuenta") { vm.ir(Pantalla.REGISTRO) }
    Enlace("Olvidé mi contraseña") { vm.ir(Pantalla.RECUPERAR_CLAVE) }
}

@Composable
internal fun RegistroCuentaScreen(vm: AppViewModel) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var usuario by rememberSaveable { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }

    Heading("Crear cuenta", "Regístrate como colaborador.")
    Campo(nombre, "Nombre completo", error = if (nombre.isNotEmpty() && !CuentaValidator.nombre(nombre)) "Ingresa un nombre de hasta 100 caracteres" else null) { nombre = it }
    Campo(correo, "Correo electrónico", email = true, error = if (correo.isNotEmpty() && !CuentaValidator.correo(correo)) "Ingresa un correo válido" else null) { correo = it }
    Campo(usuario, "Nombre de usuario", error = if (usuario.isNotEmpty() && !CuentaValidator.usuario(usuario)) "Usa entre 3 y 60 caracteres" else null) { usuario = it }
    Campo(clave, "Contraseña", password = true, error = if (clave.isNotEmpty() && !CuentaValidator.clave(clave)) "Usa al menos 8 caracteres" else null) { clave = it }

    PrimaryButton(
        "Crear cuenta",
        CuentaValidator.nombre(nombre) && CuentaValidator.correo(correo) &&
                CuentaValidator.usuario(usuario) && CuentaValidator.clave(clave)
    ) {
        vm.registrarCuenta(nombre.trim(), correo.trim(), usuario.trim(), clave)
    }

    Enlace("Ya tengo una cuenta") { vm.ir(Pantalla.LOGIN) }
}

@Composable
internal fun RecuperarClaveScreen(vm: AppViewModel) {
    var correo by rememberSaveable { mutableStateOf("") }

    Heading(
        "Recuperar contraseña",
        "Te enviaremos instrucciones al correo de tu cuenta."
    )
    Campo(correo, "Correo electrónico", email = true, error = if (correo.isNotEmpty() && !CuentaValidator.correo(correo)) "Ingresa un correo válido" else null) { correo = it }

    PrimaryButton("Enviar instrucciones", CuentaValidator.correo(correo)) {
        vm.solicitarRecuperacion(correo.trim())
    }

    Enlace("Volver al acceso") { vm.ir(Pantalla.LOGIN) }
}

@Composable
internal fun RestablecerClaveScreen(vm: AppViewModel, state: AppState) {
    var token by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }

    Heading("Cambiar contraseña", "Ingresa el código recibido y una contraseña nueva.")
    Text("Correo: ${state.correoRecuperacion}")
    Campo(token, "Código de recuperación") { token = it }
    Campo(clave, "Nueva contraseña", password = true, error = if (clave.isNotEmpty() && !CuentaValidator.clave(clave)) "Usa al menos 8 caracteres" else null) { clave = it }

    PrimaryButton(
        "Guardar contraseña",
        state.correoRecuperacion.isNotBlank() &&
                token.isNotBlank() && CuentaValidator.clave(clave)
    ) {
        vm.restablecerPassword(state.correoRecuperacion, token.trim(), clave)
    }

    Enlace("Volver al acceso") { vm.ir(Pantalla.LOGIN) }
}

@Composable
internal fun MisSolicitudesScreen(vm: AppViewModel, state: AppState) {
    Heading("Mis solicitudes", "Consulta las solicitudes asociadas a tu cuenta.")

    if (state.misSolicitudes.isEmpty()) {
        Text("Todavía no tienes solicitudes asociadas a esta cuenta.")
    } else {
        state.misSolicitudes.forEach { solicitud ->
            InfoCard {
                Text(
                    solicitud.modalidad,
                    style = MaterialTheme.typography.titleMedium
                )
                Text("Código: ${solicitud.codigoSeguimiento}")
                Text("Estado: ${estadoLegible(solicitud.estado)}")
            }
        }
    }

    OutlineButton("Volver al perfil") { vm.ir(Pantalla.PERFIL) }
}

@Composable
internal fun Campo(
    valor: String,
    etiqueta: String,
    password: Boolean = false,
    email: Boolean = false,
    error: String? = null,
    onCambio: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        isError = error != null,
        supportingText = { if (error != null) Text(error) },
        visualTransformation = if (password) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = when {
                password -> KeyboardType.Password
                email -> KeyboardType.Email
                else -> KeyboardType.Text
            }
        )
    )
}

@Composable
internal fun Enlace(texto: String, onClick: () -> Unit) {
    TextButton(onClick = onClick) { Text(texto) }
}
