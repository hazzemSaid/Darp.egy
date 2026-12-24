plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.androidx.navigation.safeargs)
    id("com.google.gms.google-services")

    id("io.sentry.android.gradle") version "6.29.0"
}

// Reads a KEY=value pair from the project-root .env file (gitignored).
// Returns an empty string when the file or the key is missing, so builds
// never break — the onboarding map simply falls back to its illustration.
fun dotenvValue(name: String): String {
    val envFile = rootProject.file(".env")
    if (!envFile.exists()) return ""
    return envFile.readLines()
        .map { it.trim() }
        .firstOrNull { it.startsWith("$name=") }
        ?.substringAfter("=")
        ?.trim()
        ?.trim('"', '\'')
        .orEmpty()
}

val maptilerApiKey = dotenvValue("MAPTILER_API_KEY")

android {
    namespace = "com.example.darp"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.darp"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "MAPTILER_API_KEY", "\"$maptilerApiKey\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    // Navigation Component: single-activity nav graph (see res/navigation/main_nav_graph.xml).
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    // MapLibre rendering for the MapTiler style used on the onboarding map hero.
    implementation("org.maplibre.gl:android-sdk:11.11.0")
    testImplementation(libs.junit)
    implementation(platform("com.google.firebase:firebase-bom:35.2.0"))
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}

sentry {
    org.set("vibi")
    projectName.set("darpegy")

    // this will upload your source code to Sentry to show it as part of the stack traces
    // disable if you don't want to expose your sources
    includeSourceContext.set(true)
}
