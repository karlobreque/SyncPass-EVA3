import java.util.Properties
import org.gradle.testing.jacoco.plugins.JacocoTaskExtension
import org.gradle.testing.jacoco.tasks.JacocoReport

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    jacoco
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

// Reutiliza el .env de la web (web/) si existe, para no duplicar credenciales.
val webEnv = Properties().apply {
    listOf("../web/.env", "../web/.env.local", "../SyncPass-Web/.env", "../SyncPass-Web/.env.local").forEach { path ->
        val file = rootProject.file(path)
        if (file.exists()) {
            file.inputStream().use { load(it) }
        }
    }
}

// Firma de release: si existe keystore.properties se firma el AAB; si no,
// el build de release sigue funcionando sin firma para no romper el CI local.
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}
val hasReleaseKeystore = keystorePropertiesFile.exists()

fun supabaseValue(key: String): String {
    val keys = buildList {
        add(key)
        add("VITE_$key")
        add("NEXT_PUBLIC_$key")
        if (key == "SUPABASE_ANON_KEY") add("SUPABASE_PUBLISHABLE_KEY")
    }
    val value = keys.firstNotNullOfOrNull { candidate ->
        localProperties.getProperty(candidate)
            ?: webEnv.getProperty(candidate)
            ?: System.getenv(candidate)
    }
    return (value ?: "").trim().trim('"')
}

android {
    namespace = "cl.kcorp.syncpass"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "cl.kcorp.syncpass"
        minSdk = 24
        targetSdk = 37
        versionCode = 7
        versionName = "1.10.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "SUPABASE_URL", "\"${supabaseValue("SUPABASE_URL")}\"")
        buildConfigField("String", "SUPABASE_ANON_KEY", "\"${supabaseValue("SUPABASE_ANON_KEY")}\"")

        // API REST en Spring Boot (local, EC2 o API Gateway).
        // Configurar en local.properties o como variable de entorno API_BASE_URL.
        // Emulador Android: http://10.0.2.2:8081
        val apiBaseUrl = (
            localProperties.getProperty("API_BASE_URL")
                ?: System.getenv("API_BASE_URL")
                ?: ""
            ).trim()
        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
    }

    signingConfigs {
        if (hasReleaseKeystore) {
            create("release") {
                storeFile = file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            if (hasReleaseKeystore) {
                signingConfig = signingConfigs.getByName("release")
            }
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.11.0")

    // Inyección de dependencias
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.androidx.navigation.compose)

    // Sincronización en segundo plano de la cola offline
    implementation("androidx.work:work-runtime-ktx:2.10.5")
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // SDK principal de AWS para Android y Cognito Identity Provider
    implementation("com.amazonaws:aws-android-sdk-core:2.77.0")
    implementation("com.amazonaws:aws-android-sdk-cognitoidentityprovider:2.77.0")

    // Retrofit & Gson (para hablar con EC2)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // Room Database (Persistencia Local para Offline-First)
    val roomVersion = "2.8.5"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")

    // Red y JSON para consumir la API REST de Supabase
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation(libs.okhttp.logging.interceptor)
    implementation("com.google.code.gson:gson:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")

    // Cámara y lectura de códigos QR
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    val cameraxVersion = "1.4.2"
    implementation("androidx.camera:camera-core:$cameraxVersion")
    implementation("androidx.camera:camera-camera2:$cameraxVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraxVersion")
    implementation("androidx.camera:camera-view:$cameraxVersion")
    implementation("com.google.mlkit:barcode-scanning:17.3.0")

    // Generación de códigos QR
    implementation("com.google.zxing:core:3.5.3")
}
// ---------------------------------------------------------------------------
// Cobertura de pruebas unitarias (JaCoCo)
// El reporte se enfoca en la lógica de dominio testeable en JVM (validador GPS,
// cuentas demo y modelos). Las pantallas Compose y clases del framework Android
// se excluyen porque requieren pruebas instrumentadas.
// Ejecutar: ./gradlew :app:jacocoDebugUnitTestReport
// ---------------------------------------------------------------------------
jacoco {
    toolVersion = "0.8.13"
}

tasks.withType<Test>().configureEach {
    extensions.configure<JacocoTaskExtension> {
        isIncludeNoLocationClasses = true
        excludes = listOf("jdk.internal.*")
    }
}

tasks.register<JacocoReport>("jacocoDebugUnitTestReport") {
    dependsOn("testDebugUnitTest")
    group = "verification"
    description = "Genera el reporte HTML/XML de cobertura de la lógica de dominio."

    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(false)
    }

    val classDirs = files(
        layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes"),
        layout.buildDirectory.dir("tmp/kotlin-classes/debug"),
    )

    classDirectories.setFrom(
        classDirs.map { dir ->
            fileTree(dir) {
                include(
                    "cl/kcorp/syncpass/data/location/**",
                    "cl/kcorp/syncpass/data/auth/DemoAuth*",
                    "cl/kcorp/syncpass/data/local/Mappers*",
                    "cl/kcorp/syncpass/data/model/**",
                    "cl/kcorp/syncpass/ui/components/DateTimeUtils*",
                )
                exclude(
                    "**/R.class",
                    "**/R$*.class",
                    "**/BuildConfig.*",
                    "**/Manifest*.*",
                    "**/*Test*.*",
                    // Requiere Android/GPS real: se valida con pruebas manuales.
                    "**/LocationProvider*",
                )
            }
        },
    )
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(
        fileTree(layout.buildDirectory) {
            include(
                "outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec",
                "jacoco/testDebugUnitTest.exec",
            )
        },
    )
}
