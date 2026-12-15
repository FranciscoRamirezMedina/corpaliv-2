package cl.corpaliv.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import cl.corpaliv.app.viewmodel.AppState
import cl.corpaliv.app.viewmodel.AppViewModel

@Composable
internal fun AdminUsuariosScreen(
    vm: AppViewModel,
    state: AppState,
    onVerSolicitudes: () -> Unit
) {
    Heading(
        "Administrar cuentas",
        "Consulta los usuarios y sus permisos."
    )

    if (state.cuentasAdmin.isEmpty()) {
        Text("No hay cuentas registradas.")
    }

    state.cuentasAdmin.forEach { cuenta ->
        val esCuentaPropia =
            cuenta.nombreUsuario.equals(state.usuarioGestion, ignoreCase = true)

        var menuRolAbierto by remember(cuenta.id) {
            mutableStateOf(false)
        }

        InfoCard {
            Text(
                cuenta.nombreCompleto,
                color = Navy,
                style = MaterialTheme.typography.titleMedium
            )
            Text("Usuario: ${cuenta.nombreUsuario}", color = Navy)
            Text("Correo: ${cuenta.correo}", color = Navy)
            Text("Rol actual: ${cuenta.rol}", color = Navy)
            Text(
                if (cuenta.activo) "Cuenta activa" else "Cuenta desactivada",
                color = if (cuenta.activo) Green else MaterialTheme.colorScheme.error
            )

            TextButton(
                enabled = !esCuentaPropia,
                onClick = { menuRolAbierto = true }
            ) {
                Text(if (esCuentaPropia) "Tu cuenta" else "Cambiar rol")
            }

            DropdownMenu(
                expanded = menuRolAbierto,
                onDismissRequest = { menuRolAbierto = false }
            ) {
                listOf(
                    "VISITANTE",
                    "COLABORADOR",
                    "GESTOR",
                    "ADMINISTRADOR"
                ).forEach { rol ->
                    DropdownMenuItem(
                        text = { Text(rol) },
                        enabled = !esCuentaPropia && rol != cuenta.rol,
                        onClick = {
                            menuRolAbierto = false
                            vm.cambiarRolCuenta(cuenta.id, rol)
                        }
                    )
                }
            }

            Row(
                modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Cuenta habilitada")
                Switch(
                    checked = cuenta.activo,
                    enabled = !esCuentaPropia,
                    onCheckedChange = { activo ->
                        vm.cambiarEstadoCuenta(cuenta.id, activo)
                    }
                )
            }

            if (esCuentaPropia) {
                Text(
                    "No puedes cambiar tu propio rol ni desactivar tu cuenta.",
                    color = Navy,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }

    OutlineButton("Ver solicitudes") {
        onVerSolicitudes()
    }

    OutlineButton("Cerrar sesión") {
        vm.salir()
    }
}