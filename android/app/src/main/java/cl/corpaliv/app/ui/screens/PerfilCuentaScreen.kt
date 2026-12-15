package cl.corpaliv.app.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.corpaliv.app.data.CameraUriFactory
import cl.corpaliv.app.data.importarFotoGaleria
import cl.corpaliv.app.viewmodel.CuentaValidator
import cl.corpaliv.app.viewmodel.AppState
import cl.corpaliv.app.viewmodel.AppViewModel
import cl.corpaliv.app.viewmodel.Pantalla
import cl.corpaliv.app.viewmodel.PerfilFotoViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun PerfilCuentaScreen(vm: AppViewModel, state: AppState) {
    val fotoVm: PerfilFotoViewModel = viewModel()
    val cuenta = state.cuenta

    if (cuenta == null) {
        Heading("Mi perfil", "Inicia sesión para consultar tu cuenta.")
        PrimaryButton("Ir al inicio de sesión") { vm.ir(Pantalla.LOGIN) }
        return
    }

    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    val fotoGuardada by remember(cuenta.nombreUsuario) {
        fotoVm.observarFoto(cuenta.nombreUsuario)
    }.collectAsState(initial = null)

    var nombre by remember(cuenta.id) { mutableStateOf(cuenta.nombreCompleto) }
    var correo by remember(cuenta.id) { mutableStateOf(cuenta.correo) }
    var uriPendiente by rememberSaveable { mutableStateOf<String?>(null) }
    var imagen by remember { mutableStateOf<ImageBitmap?>(null) }
    var errorFoto by remember { mutableStateOf<String?>(null) }
    var importando by remember { mutableStateOf(false) }

    val tomarFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { guardada ->
        if (guardada && uriPendiente != null) {
            fotoVm.guardarFoto(cuenta.nombreUsuario, uriPendiente!!)
            errorFoto = null
        }
        uriPendiente = null
    }

    val elegirFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { seleccionada ->
        if (seleccionada != null) {
            scope.launch {
                importando = true
                errorFoto = null

                try {
                    val destino = withContext(Dispatchers.IO) {
                        importarFotoGaleria(contexto, seleccionada)
                    }
                    fotoVm.guardarFoto(cuenta.nombreUsuario, destino.toString())
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    errorFoto = "No se pudo guardar la imagen seleccionada."
                } finally {
                    importando = false
                }
            }
        }
    }

    LaunchedEffect(fotoGuardada) {
        imagen = fotoGuardada?.let { textoUri ->
            withContext(Dispatchers.IO) {
                runCatching {
                    val opciones = BitmapFactory.Options().apply {
                        inSampleSize = 4
                    }
                    contexto.contentResolver.openInputStream(Uri.parse(textoUri))
                        ?.use {
                            BitmapFactory.decodeStream(it, null, opciones)
                                ?.asImageBitmap()
                        }
                }.getOrNull()
            }
        }
    }

    Heading("Mi perfil", "Administra los datos de tu cuenta.")

    imagen?.let {
        Image(
            bitmap = it,
            contentDescription = "Foto de perfil",
            modifier = Modifier.fillMaxWidth().height(200.dp),
            contentScale = ContentScale.Crop
        )
    }

    PrimaryButton("Tomar foto de perfil", enabled = !importando) {
        try {
            val uri = CameraUriFactory.crearUri(contexto)
            uriPendiente = uri.toString()
            tomarFoto.launch(uri)
        } catch (e: Exception) {
            errorFoto = "No se pudo abrir la cámara."
        }
    }

    PrimaryButton(
        if (importando) "Guardando imagen…" else "Elegir de galería",
        enabled = !importando
    ) {
        try {
            elegirFoto.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        } catch (e: Exception) {
            errorFoto = "No se pudo abrir la galería."
        }
    }

    if (fotoGuardada != null) {
        TextButton(onClick = { fotoVm.eliminarFoto(cuenta.nombreUsuario) }) {
            Text("Eliminar foto del perfil")
        }
    }

    errorFoto?.let {
        Text(it, color = MaterialTheme.colorScheme.error)
    }

    Campo(nombre, "Nombre completo", error = if (!CuentaValidator.nombre(nombre)) "Ingresa un nombre de hasta 100 caracteres" else null) { nombre = it }
    Campo(correo, "Correo electrónico", email = true, error = if (!CuentaValidator.correo(correo)) "Ingresa un correo válido" else null) { correo = it }

    Text("Usuario: ${cuenta.nombreUsuario}")
    Text("Rol: ${cuenta.rol}")

    PrimaryButton(
        "Guardar perfil",
        CuentaValidator.nombre(nombre) && CuentaValidator.correo(correo)
    ) {
        vm.actualizarPerfil(nombre.trim(), correo.trim())
    }

    OutlineButton("Mis solicitudes") { vm.ir(Pantalla.MIS_SOLICITUDES) }
    Enlace("Cambiar contraseña") { vm.ir(Pantalla.RECUPERAR_CLAVE) }
    OutlineButton("Cerrar sesión") { vm.salir() }
}
