# CORPALIV 2.0

Aplicación Android para conocer las iniciativas de CORPALIV, enviar solicitudes de colaboración y consultar su estado. Es un proyecto académico independiente.

**Asignatura:** DSY1105 — Desarrollo de Aplicaciones Móviles
**Equipo:** 08
**Integrantes:** Maximiliano Ureta y Francisco Ramirez

## Funciones

- Consultar la Escuela Especial Jan Van Dijk, el Programa de Inclusión Laboral y el Taller Sociolaboral.
- Registrar una cuenta de colaborador, editar el perfil y recuperar la contraseña.
- Guardar una foto de perfil desde la cámara o la galería.
- Enviar solicitudes, guardar el código de seguimiento y consultar solicitudes propias.
- Gestionar solicitudes desde el acceso de gestor.
- Administrar roles y el estado de las cuentas desde el acceso de administrador.
- Consultar el próximo feriado mediante una API externa.

Los textos institucionales se basan en [CORPALIV](https://corpaliv.cl/), su [Escuela Jan Van Dijk](https://corpaliv.cl/nuestra-escuela/) y [Alba Lab](https://corpaliv.cl/red-socio-laboral/). Las solicitudes y cuentas de esta versión son de prueba.

## Estructura

- `android/` contiene la aplicación Kotlin con Jetpack Compose, MVVM y Retrofit.
- `backend/ms-contenidos/` sirve el catálogo de programas.
- `backend/ms-vinculacion/` gestiona cuentas y solicitudes con Spring Boot y Spring Security.
- `database/` contiene el script de creación de bases MySQL.
- `docs/` contiene instrucciones y evidencia técnica.
- `entregables/` contiene el APK firmado.

## Ejecución

Se necesita JDK 21, Android Studio con SDK 36, MySQL 8.4 y acceso a Internet para descargar dependencias. Para probar la recuperación de clave se utiliza un servidor SMTP local, como Mailpit.

1. Crea las bases y los usuarios de MySQL siguiendo [la guía de ejecución](docs/ejecucion-local.md).
2. Configura las variables de entorno de cada servicio y arráncalos en terminales separadas.
3. Comprueba que `http://127.0.0.1:8081/actuator/health` y `http://127.0.0.1:8082/actuator/health` respondan `UP`.
4. Abre `android/` en Android Studio y ejecuta la app en el emulador. El emulador accede al computador mediante `10.0.2.2`.

La configuración HTTP del APK firmado se limita al acceso local de la demostración. Para un despliegue público se requiere HTTPS.

## Rutas principales

| Servicio | Método y ruta |
|---|---|
| Contenidos | `GET /programas`, `GET /programas/{id}` |
| Vinculación | `POST /solicitudes`, `GET /seguimiento/{codigo}` |
| Cuentas | `POST /cuentas/registro`, `GET /cuentas/perfil`, `PUT /cuentas/perfil` |
| Cuentas | `GET /cuentas/mis-solicitudes`, `POST /cuentas/recuperar-clave`, `POST /cuentas/restablecer-clave` |
| Gestión | `GET /admin/sesion`, `GET /admin/solicitudes`, `PUT /admin/solicitudes/{id}`, `DELETE /admin/solicitudes/{id}` |
| Administración | `GET /admin/usuarios`, `PUT /admin/usuarios/{id}/rol`, `PUT /admin/usuarios/{id}/estado` |

## Pruebas

Desde la raíz del proyecto en PowerShell

```powershell
.\android\gradlew.bat -p .\android :app:jacocoLogicReport :app:jacocoAppReport
.\backend\ms-contenidos\mvnw.cmd -f .\backend\ms-contenidos\pom.xml test
.\backend\ms-vinculacion\mvnw.cmd -f .\backend\ms-vinculacion\pom.xml test
```

Los informes de líneas de Android registran 87,77 % en las clases de lógica seleccionadas y 31,27 % en la aplicación completa. Los informes XML están en `docs/`.

## Entrega

El APK firmado se encuentra en `entregables/CORPALIV-2-firmado.apk`. El almacén de firma se conserva localmente en `C:\Users\fandr\corpaliv-firma.jks`. La contraseña se conserva fuera del repositorio.

[Tablero de Trello — CORPALIV, Equipo 08](https://trello.com/b/NTJYMzkT/mi-tablero-de-trello)

## Generar un APK firmado

Configura las variables de firma en PowerShell con tu almacén y alias. Las contraseñas se solicitan de forma oculta y se mantienen en la sesión actual.

```powershell
$env:CORPALIV_KEYSTORE_PATH = "C:\Users\fandr\corpaliv-firma.jks"
$env:CORPALIV_KEY_ALIAS = "corpaliv"
$almacen = Read-Host "Contraseña del almacén" -AsSecureString
$llave = Read-Host "Contraseña de la llave" -AsSecureString
$env:CORPALIV_KEYSTORE_PASSWORD = [System.Net.NetworkCredential]::new("", $almacen).Password
$env:CORPALIV_KEY_PASSWORD = [System.Net.NetworkCredential]::new("", $llave).Password
.\android\gradlew.bat -p .\android :app:assembleRelease
Remove-Item Env:CORPALIV_KEYSTORE_PATH, Env:CORPALIV_KEY_ALIAS, Env:CORPALIV_KEYSTORE_PASSWORD, Env:CORPALIV_KEY_PASSWORD
```

El APK se genera en `android/app/build/outputs/apk/release/`. Sin estas variables, la compilación release queda sin firmar. Mantén el almacén y sus contraseñas fuera del repositorio.

La marca gráfica de la interfaz es una adaptación del proyecto. La foto de perfil se conserva mediante DataStore y archivos privados del dispositivo. Los cambios de pantalla usan `AnimatedContent`.
