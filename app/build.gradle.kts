import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.tasks.testing.Test
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.ksp)
    alias(libs.plugins.dagger.hilt.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.android.junit)
}

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localPropertiesFile.inputStream().use { localProperties.load(it) }
}

val versionTagRegex = Regex("""^v(\d+)\.(\d+)$""")
val gitTagOutput = runCatching {
    providers.exec {
        commandLine("git", "describe", "--tags", "--abbrev=0", "--match", "v[0-9]*.[0-9]*")
        isIgnoreExitValue = true
    }.let { exec ->
        if (exec.result.get().exitValue == 0) {
            exec.standardOutput.asText.get().trim()
        } else {
            null
        }
    }
}.getOrNull()

val parsedVersion = gitTagOutput?.let { versionTagRegex.matchEntire(it) }?.let { match ->
    val major = match.groupValues[1].toInt()
    val minor = match.groupValues[2].toInt()
    require(minor < 100) { "Minor version in tag '$gitTagOutput' must be less than 100" }
    (major * 100 + minor) to "$major.$minor"
} ?: (100 to "1.0")

val appVersionCode = parsedVersion.first
val appVersionName = parsedVersion.second

base {
    archivesName.set("punkapp-$appVersionName")
}

configure<ApplicationExtension> {
    namespace = "io.github.alxiw.punkapp"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "io.github.alxiw.punkapp"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = appVersionCode
        versionName = appVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        testInstrumentationRunnerArguments["runnerBuilder"] =
            "de.mannodermaus.junit5.AndroidJUnit5Builder"
    }

    val keystorePath = System.getenv("KEYSTORE_PATH")?.takeIf { it.isNotBlank() }
        ?: localProperties.getProperty("keystore_path")?.takeIf { it.isNotBlank() }
    val keystorePassword = System.getenv("KEYSTORE_PASSWORD")?.takeIf { it.isNotBlank() }
        ?: localProperties.getProperty("keystore_password")?.takeIf { it.isNotBlank() }
    val releaseKeyAlias = System.getenv("KEY_ALIAS")?.takeIf { it.isNotBlank() }
        ?: localProperties.getProperty("key_alias")?.takeIf { it.isNotBlank() }
    val releaseKeyPassword = System.getenv("KEY_PASSWORD")?.takeIf { it.isNotBlank() }
        ?: localProperties.getProperty("key_password")?.takeIf { it.isNotBlank() }
    val releaseKeystoreFile = keystorePath?.let { rootProject.file(it) }
    val hasReleaseSigning = releaseKeystoreFile != null &&
        releaseKeystoreFile.exists() &&
        keystorePassword != null &&
        releaseKeyAlias != null &&
        releaseKeyPassword != null

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = releaseKeystoreFile
                storePassword = keystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":data"))
    implementation(project(":presentation"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.material)

    // DI
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // Images
    implementation(libs.coil)

    // Compose
    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    debugImplementation(libs.compose.ui.tooling)

    // Test
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)

    androidTestImplementation(platform(libs.junit.android.bom))
    androidTestImplementation(libs.junit.jupiter)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidjunit.test.core)
    androidTestRuntimeOnly(libs.androidjunit.test.runner)
}
