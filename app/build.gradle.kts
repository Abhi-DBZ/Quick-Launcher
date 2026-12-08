import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// keystore/ is private (not in git). Without it, builds fall back to the debug key.
val keyFile = rootProject.file("keystore/key.properties")
val keyProps = Properties().apply { if (keyFile.exists()) keyFile.inputStream().use { load(it) } }
val hasKey = keyFile.exists()

// In-app "What's new" card: the newest section of CHANGELOG.md (the release being built),
// baked into BuildConfig.WHATS_NEW as a Java string literal (non-ASCII escaped as \uXXXX).
// Note: CI reads the version with a grep on this file, so the word for it appears only once below.
fun whatsNewLiteral(file: java.io.File): String {
    val section = if (file.exists()) {
        file.readLines(Charsets.UTF_8)
            .dropWhile { !it.startsWith("## ") }
            .drop(1)
            .takeWhile { !it.startsWith("## ") }
            .joinToString("\n")
            .trim()
    } else ""
    val sb = StringBuilder("\"")
    for (c in section) {
        when {
            c == '\\' -> sb.append("\\\\")
            c == '"' -> sb.append("\\\"")
            c == '\n' -> sb.append("\\n")
            c == '\r' -> {}
            c.code < 32 || c.code > 126 -> sb.append(String.format("\\u%04x", c.code))
            else -> sb.append(c)
        }
    }
    return sb.append("\"").toString()
}

android {
    namespace = "com.quicklauncher.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.quicklauncher.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 30
        versionName = "0.25.1"
        buildConfigField("String", "WHATS_NEW", whatsNewLiteral(rootProject.file("CHANGELOG.md")))
    }

    signingConfigs {
        if (hasKey) create("releaseKey") {
            storeFile = rootProject.file("keystore/" + keyProps.getProperty("storeFile"))
            storePassword = keyProps.getProperty("storePassword")
            keyAlias = keyProps.getProperty("keyAlias")
            keyPassword = keyProps.getProperty("keyPassword")
        }
    }

    buildTypes {
        debug {
            if (hasKey) signingConfig = signingConfigs.getByName("releaseKey")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = if (hasKey) signingConfigs.getByName("releaseKey") else signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.18.0")
    implementation("androidx.activity:activity-compose:1.12.4")
    implementation(platform("androidx.compose:compose-bom:2026.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
    implementation("com.materialkolor:material-kolor:4.1.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation("androidx.work:work-runtime-ktx:2.11.2")
    implementation("com.google.android.gms:play-services-code-scanner:16.1.0")
    // The code scanner pulls in an old androidx.fragment; lint (release) needs 1.3.0+ for the
    // Activity Result API, so pin a current one
    implementation("androidx.fragment:fragment-ktx:1.8.9")
    // Updater downloads: IPv4-first DNS so a poor IPv6 route to GitHub's download host cannot stall it
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    // Installs the baseline profile (src/main/baseline-prof.txt) on sideloaded updates
    implementation("androidx.profileinstaller:profileinstaller:1.4.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20250517")
}
