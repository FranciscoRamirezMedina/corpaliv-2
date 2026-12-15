package cl.corpaliv.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.Alignment
import cl.corpaliv.app.R
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.corpaliv.app.viewmodel.AppViewModel
import cl.corpaliv.app.viewmodel.Pantalla

internal val Navy = Color(0xFF302638)
internal val Teal = Color(0xFF550087)
internal val Green = Color(0xFF456514)
internal val Cream = Color(0xFFF8F5FA)
internal val MarcaRosa = Color(0xFFD6067E)
internal val MarcaAmarillo = Color(0xFFDCDB06)
internal val MarcaCeleste = Color(0xFF6EC1E4)
internal val CardShape = RoundedCornerShape(16.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CorpalivApp(vm: AppViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    var menuOpen by remember { mutableStateOf(false) }
    var mostrarUsuariosAdmin by remember { mutableStateOf(false) }

    LaunchedEffect(vm) {
        vm.cargarProgramas()
        vm.cargarFeriado()
    }

    LaunchedEffect(state.esAdministrador, state.gestorAutenticado) {
        mostrarUsuariosAdmin =
            state.esAdministrador && state.gestorAutenticado
    }

    val pantallasPublicas = setOf(
        Pantalla.INICIO,
        Pantalla.PROGRAMAS,
        Pantalla.DETALLE,
        Pantalla.COLABORAR,
        Pantalla.CONFIRMACION,
        Pantalla.SEGUIMIENTO,
        Pantalla.SOBRE
    )

    val scheme = lightColorScheme(
        primary = Teal,
        secondary = Green,
        background = Cream,
        surface = Color.White,
        onPrimary = Color.White,
        onSecondary = Color.White,
        onSurface = Navy,
        onSurfaceVariant = Navy,
        secondaryContainer = Teal.copy(alpha = 0.18f),
        onSecondaryContainer = Navy
    )

    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            containerColor = Cream,
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(painterResource(R.drawable.marca_corpaliv), contentDescription = null, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("CORPALIV", fontWeight = FontWeight.Bold)
                        }
                    },
                    navigationIcon = {
                        if (state.pantalla !in setOf(
                                Pantalla.INICIO,
                                Pantalla.PROGRAMAS,
                                Pantalla.COLABORAR,
                                Pantalla.GESTION
                            )
                        ) {
                            IconButton(
                                onClick = {
                                    val destino = when (state.pantalla) {
                                        Pantalla.DETALLE -> Pantalla.PROGRAMAS
                                        Pantalla.GESTION_DETALLE -> Pantalla.GESTION
                                        Pantalla.REGISTRO,
                                        Pantalla.RECUPERAR_CLAVE,
                                        Pantalla.RESTABLECER_CLAVE -> Pantalla.LOGIN
                                        Pantalla.LOGIN_GESTOR -> Pantalla.INICIO
                                        Pantalla.MIS_SOLICITUDES -> Pantalla.PERFIL
                                        else -> Pantalla.INICIO
                                    }
                                    vm.ir(destino)
                                }
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver"
                                )
                            }
                        }
                    },
                    actions = {
                        androidx.compose.foundation.layout.Box {
                            IconButton(onClick = { menuOpen = true }) {
                                Icon(
                                    Icons.Default.Menu,
                                    contentDescription = "Abrir menú"
                                )
                            }

                            DropdownMenu(
                                expanded = menuOpen,
                                onDismissRequest = { menuOpen = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Seguimiento") },
                                    onClick = {
                                        menuOpen = false
                                        vm.ir(Pantalla.SEGUIMIENTO)
                                    }
                                )

                                DropdownMenuItem(
                                    text = { Text("Sobre CORPALIV") },
                                    onClick = {
                                        menuOpen = false
                                        vm.ir(Pantalla.SOBRE)
                                    }
                                )

                                if (state.cuenta == null &&
                                    !state.gestorAutenticado
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Acceso a cuenta") },
                                        onClick = {
                                            menuOpen = false
                                            vm.ir(Pantalla.LOGIN)
                                        }
                                    )

                                    DropdownMenuItem(
                                        text = { Text("Acceso gestor") },
                                        onClick = {
                                            menuOpen = false
                                            vm.ir(Pantalla.LOGIN_GESTOR)
                                        }
                                    )
                                }

                                if (state.cuenta != null &&
                                    !state.gestorAutenticado
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Mi perfil") },
                                        onClick = {
                                            menuOpen = false
                                            vm.ir(Pantalla.PERFIL)
                                        }
                                    )

                                    DropdownMenuItem(
                                        text = { Text("Mis solicitudes") },
                                        onClick = {
                                            menuOpen = false
                                            vm.ir(Pantalla.MIS_SOLICITUDES)
                                        }
                                    )

                                    DropdownMenuItem(
                                        text = { Text("Cerrar sesión") },
                                        onClick = {
                                            menuOpen = false
                                            vm.salir()
                                        }
                                    )
                                }

                                if (state.gestorAutenticado) {
                                    if (state.esAdministrador) {
                                        DropdownMenuItem(
                                            text = { Text("Administrar cuentas") },
                                            onClick = {
                                                menuOpen = false
                                                mostrarUsuariosAdmin = true
                                                vm.cargarUsuariosAdmin()
                                            }
                                        )
                                    }

                                    DropdownMenuItem(
                                        text = { Text("Solicitudes") },
                                        onClick = {
                                            menuOpen = false
                                            mostrarUsuariosAdmin = false
                                            vm.cargarSolicitudes()
                                        }
                                    )

                                    DropdownMenuItem(
                                        text = { Text("Cerrar sesión") },
                                        onClick = {
                                            menuOpen = false
                                            mostrarUsuariosAdmin = false
                                            vm.salir()
                                        }
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Navy,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            },
            bottomBar = {
                if (state.pantalla in pantallasPublicas) {
                    NavigationBar(containerColor = Color.White) {
                        val opciones = listOf(
                            Triple("Inicio", Icons.Default.Home, Pantalla.INICIO),
                            Triple("Programas", Icons.Default.School, Pantalla.PROGRAMAS),
                            Triple(
                                "Colaborar",
                                Icons.Default.FavoriteBorder,
                                Pantalla.COLABORAR
                            )
                        )

                        opciones.forEach { (label, icon, destino) ->
                            NavigationBarItem(
                                selected = state.pantalla == destino,
                                onClick = { vm.ir(destino) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Navy,
                                    selectedTextColor = Navy,
                                    indicatorColor = Teal.copy(alpha = 0.18f)
                                )
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (state.cargando && state.pantalla != Pantalla.INICIO) {
                    androidx.compose.material3.LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                state.error?.let { error ->
                    InfoCard {
                        Text(error, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = vm::limpiarError) {
                            Text("Cerrar")
                        }
                    }
                }

                state.mensajeCuenta?.let { mensaje ->
                    InfoCard {
                        Text(mensaje, color = Navy)
                        TextButton(onClick = vm::limpiarMensajeCuenta) {
                            Text("Cerrar")
                        }
                    }
                }

                AnimatedContent(
                    targetState = state.pantalla,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                    label = "Cambio de pantalla"
                ) { pantalla ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                when (pantalla) {
                    Pantalla.INICIO -> Inicio(vm)
                    Pantalla.PROGRAMAS -> Programas(vm)
                    Pantalla.DETALLE -> Detalle(vm, state)
                    Pantalla.COLABORAR -> Colaborar(vm)
                    Pantalla.CONFIRMACION -> Confirmacion(vm, state.codigo)
                    Pantalla.SEGUIMIENTO -> Seguimiento(vm, state)
                    Pantalla.SOBRE -> Sobre()

                    Pantalla.LOGIN -> AccesoCuenta(vm)
                    Pantalla.LOGIN_GESTOR -> Login(vm)
                    Pantalla.REGISTRO -> RegistroCuentaScreen(vm)
                    Pantalla.RECUPERAR_CLAVE -> RecuperarClaveScreen(vm)
                    Pantalla.RESTABLECER_CLAVE ->
                        RestablecerClaveScreen(vm, state)
                    Pantalla.PERFIL -> PerfilCuentaScreen(vm, state)
                    Pantalla.MIS_SOLICITUDES ->
                        MisSolicitudesScreen(vm, state)

                    Pantalla.GESTION -> {
                        if (state.esAdministrador && mostrarUsuariosAdmin) {
                            AdminUsuariosScreen(
                                vm = vm,
                                state = state,
                                onVerSolicitudes = {
                                    mostrarUsuariosAdmin = false
                                    vm.cargarSolicitudes()
                                }
                            )
                        } else {
                            Gestion(vm, state)
                        }
                    }

                    Pantalla.GESTION_DETALLE -> GestionDetalle(vm, state)
                }
                }
                }
            }
        }
    }
}

@Composable
internal fun Heading(title: String, subtitle: String? = null) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = Navy
    )

    if (subtitle != null) {
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = Navy.copy(alpha = 0.85f)
        )
    }
}

@Composable
internal fun PrimaryButton(
    text: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Teal)
    ) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun OutlineButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Navy)
    ) {
        Text(text, color = Navy, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun InfoCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

internal fun estadoLegible(estado: String) = when (estado) {
    "RECIBIDA" -> "Recibida"
    "EN_REVISION" -> "En revisión"
    "CONTACTADO" -> "Contactado"
    "CONCRETADO" -> "Concretado"
    "DESCARTADO" -> "Descartado"
    else -> estado
}
