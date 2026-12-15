plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("jacoco")
}

val firmaRuta = providers.environmentVariable("CORPALIV_KEYSTORE_PATH").orNull
val firmaClave = providers.environmentVariable("CORPALIV_KEYSTORE_PASSWORD").orNull
val firmaAlias = providers.environmentVariable("CORPALIV_KEY_ALIAS").orNull
val firmaClaveEntrada = providers.environmentVariable("CORPALIV_KEY_PASSWORD").orNull
val datosFirma = listOf(firmaRuta, firmaClave, firmaAlias, firmaClaveEntrada)
require(datosFirma.all { it.isNullOrBlank() } || datosFirma.all { !it.isNullOrBlank() }) {
    "Configura todas las variables de firma o ninguna."
}

android {
    signingConfigs {
        if (!firmaRuta.isNullOrBlank()) {
            create("entrega") {
                storeFile = file(firmaRuta)
                storePassword = firmaClave
                keyAlias = firmaAlias
                keyPassword = firmaClaveEntrada
            }
        }
    }
    namespace = "cl.corpaliv.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "cl.corpaliv.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (!firmaRuta.isNullOrBlank()) signingConfig = signingConfigs.getByName("entrega")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
}

dependencies {
    implementation("androidx.core:core-ktx:1.10.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.datastore:datastore-preferences:1.2.1")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
}

jacoco { toolVersion = "0.8.13" }

tasks.register<JacocoReport>("jacocoLogicReport") {
    dependsOn("testDebugUnitTest")
    executionData(layout.buildDirectory.file("jacoco/testDebugUnitTest.exec"))
    sourceDirectories.setFrom(files("src/main/java"))
    classDirectories.setFrom(fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) {
        include("cl/corpaliv/app/viewmodel/AppViewModel*", "cl/corpaliv/app/viewmodel/AppState*", "cl/corpaliv/app/viewmodel/Pantalla*",
            "cl/corpaliv/app/data/repository/ApiRepository*", "cl/corpaliv/app/viewmodel/FormularioValidator*", "cl/corpaliv/app/viewmodel/CuentaValidator*")
    })
    reports { xml.required.set(true); html.required.set(true) }
}

tasks.register<JacocoReport>("jacocoAppReport") {
    dependsOn("testDebugUnitTest")
    executionData(layout.buildDirectory.file("jacoco/testDebugUnitTest.exec"))
    sourceDirectories.setFrom(files("src/main/java"))
    classDirectories.setFrom(fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) {
        include("cl/corpaliv/app/**")
    })
    reports { xml.required.set(true); html.required.set(true) }
}
