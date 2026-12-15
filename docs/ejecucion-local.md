# Ejecución local de CORPALIV 2.0

Esta guía explica cómo iniciar MySQL, los dos microservicios y la aplicación Android en Windows.

## Requisitos

- Git.
- JDK 21. Los servicios están configurados para Java 17 y también pueden ejecutarse con JDK 21.
- Android Studio con Android SDK 36 y un emulador.
- MySQL 8.4 escuchando en `localhost:3306`.
- Acceso a Internet para descargar dependencias y consultar la API de feriados.

## 1. Crear las bases de datos

Inicia MySQL. Desde MySQL Workbench, abre y ejecuta:

```text
database/01-create-databases.sql
```

El script crea las bases `corpaliv_contenidos` y `corpaliv_vinculacion`.

Cada microservicio usa un usuario distinto. Si todavía no existen, créalos en MySQL con contraseñas propias:

```sql
CREATE USER IF NOT EXISTS 'corpaliv_contenidos_app'@'localhost'
IDENTIFIED BY 'REEMPLAZA_CON_TU_CLAVE';

CREATE USER IF NOT EXISTS 'corpaliv_vinculacion_app'@'localhost'
IDENTIFIED BY 'REEMPLAZA_CON_OTRA_CLAVE';

GRANT ALL PRIVILEGES ON corpaliv_contenidos.*
TO 'corpaliv_contenidos_app'@'localhost';

GRANT ALL PRIVILEGES ON corpaliv_vinculacion.*
TO 'corpaliv_vinculacion_app'@'localhost';
```

Reemplaza los dos textos de contraseña antes de ejecutar las sentencias. No guardes contraseñas reales en los archivos SQL ni en GitHub.

## 2. Iniciar el servicio de contenidos

Abre una ventana de PowerShell en la carpeta raíz del repositorio y ejecuta:

```powershell
cd .\backend\ms-contenidos

$env:CORPALIV_CONTENIDOS_DB_USER = "corpaliv_contenidos_app"
$env:CORPALIV_CONTENIDOS_DB_PASSWORD = Read-Host "Contraseña MySQL de contenidos" -AsSecureString
$env:CORPALIV_CONTENIDOS_DB_PASSWORD = [System.Net.NetworkCredential]::new("", $env:CORPALIV_CONTENIDOS_DB_PASSWORD).Password

.\mvnw.cmd spring-boot:run
```

Deja esa ventana abierta mientras uses la aplicación. Spring crea o actualiza las tablas al iniciar el servicio.

## 3. Iniciar el servicio de vinculación

Abre otra ventana de PowerShell en la carpeta raíz del repositorio y ejecuta:

```powershell
cd .\backend\ms-vinculacion

$env:CORPALIV_VINCULACION_DB_USER = "corpaliv_vinculacion_app"
$env:CORPALIV_VINCULACION_DB_PASSWORD = Read-Host "Contraseña MySQL de vinculación" -AsSecureString
$env:CORPALIV_VINCULACION_DB_PASSWORD = [System.Net.NetworkCredential]::new("", $env:CORPALIV_VINCULACION_DB_PASSWORD).Password

$env:CORPALIV_GESTOR_USER = "gestor-demo"
$env:CORPALIV_GESTOR_PASSWORD = Read-Host "Contraseña para el gestor de demostración" -AsSecureString
$env:CORPALIV_GESTOR_PASSWORD = [System.Net.NetworkCredential]::new("", $env:CORPALIV_GESTOR_PASSWORD).Password

$env:CORPALIV_ADMIN_USER = "admin-demo"
$env:CORPALIV_ADMIN_EMAIL = "admin-demo@example.com"
$env:CORPALIV_ADMIN_PASSWORD = Read-Host "Contraseña del administrador" -AsSecureString
$env:CORPALIV_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new("", $env:CORPALIV_ADMIN_PASSWORD).Password

.\mvnw.cmd spring-boot:run
```

La aplicación crea el usuario gestor la primera vez que inicia, si las variables del gestor están configuradas y ese usuario aún no existe. Si ya tienes un gestor guardado en la base, debes ingresar con las credenciales que se usaron al crearlo.

## 4. Comprobar los servicios

Con las dos ventanas de los microservicios abiertas, ejecuta en otra terminal:

```powershell
Invoke-RestMethod http://127.0.0.1:8081/actuator/health
Invoke-RestMethod http://127.0.0.1:8082/actuator/health
```

Ambas respuestas deben mostrar:

```text
status
------
UP
```

Si un servicio no inicia, revisa primero que MySQL esté activo, que la base correspondiente exista y que el usuario y la contraseña sean correctos.

## 5. Abrir y ejecutar Android

1. Abre Android Studio.
2. Selecciona **Open** y elige la carpeta `android/` dentro del repositorio.
3. Espera a que Gradle termine la sincronización.
4. Selecciona un emulador y pulsa **Run**.

El emulador utiliza `10.0.2.2` para conectarse a los servicios del computador. La configuración de esta versión usa los puertos `8081` y `8082`. No reemplaces esas direcciones por `localhost` en el emulador.

También puedes compilar desde PowerShell, ubicado en la raíz del repositorio:

```powershell
.\android\gradlew.bat -p .\android :app:assembleDebug
```

El SDK de Android y `local.properties` son configuraciones locales de cada PC. No agregues `local.properties` al repositorio.

## 6. API externa

La app consulta los feriados en:

```text
https://api.roison.cl/feriados.json
```

Para ver esa información se necesita conexión a Internet. Si la API no responde, los programas y solicitudes siguen dependiendo de los microservicios propios.

## Detener los servicios

En cada ventana de PowerShell donde ejecutaste `spring-boot:run`, presiona **Ctrl+C**. Cierra el emulador desde Android Studio cuando termines.
## Correo de recuperación

Vinculación usa SMTP en localhost:1025 por defecto. Para una demostración local con Docker, inicia Mailpit si ya existe el contenedor.

```powershell
docker start corpaliv-mailpit
```

Si aún no existe, créalo una sola vez.

```powershell
docker run --name corpaliv-mailpit -p 127.0.0.1:1025:1025 -p 127.0.0.1:8025:8025 -d axllent/mailpit
```

Los mensajes de prueba se consultan en http://127.0.0.1:8025. La cuenta de administrador se crea al iniciar Vinculación si las variables indicadas están configuradas y la cuenta aún no existe.

## APK firmado

En Android Studio selecciona Build → Generate Signed App Bundle or APK → APK. Elige el almacén de firma local y la variante release. Conserva el archivo .jks fuera del repositorio. El APK firmado de la entrega se encuentra en entregables/.