plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.openfin"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.example.openfin"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        // Groq Cloud (OpenAI-compatible) — used by the on-device SMS→transaction parser.
        // Security is out of scope for this graduation project, so the key lives in the repo.
        val groqBaseUrl = "\"https://api.groq.com/openai/v1/\""
        val groqModel = "\"openai/gpt-oss-120b\""
        val groqApiKey = "\"YOUR_GROQ_API_KEY_HERE\""

        debug {
            // Deployed backend on Vercel (live). Local-dev alternative:
            // "http://10.0.2.2:3000/" — the emulator's alias for the host's localhost.
            buildConfigField("String", "BASE_URL", "\"https://openfin-backend.vercel.app/\"")
            buildConfigField("String", "GROQ_BASE_URL", groqBaseUrl)
            buildConfigField("String", "GROQ_MODEL", groqModel)
            buildConfigField("String", "GROQ_API_KEY", groqApiKey)
        }
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Deployed backend on Vercel (live).
            buildConfigField("String", "BASE_URL", "\"https://openfin-backend.vercel.app/\"")
            buildConfigField("String", "GROQ_BASE_URL", groqBaseUrl)
            buildConfigField("String", "GROQ_MODEL", groqModel)
            buildConfigField("String", "GROQ_API_KEY", groqApiKey)
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
      compose = true
      aidl = false
      buildConfig = true
      shaders = false
    }

    packaging {
      resources {
        excludes += "/META-INF/{AL2.0,LGPL2.1}"
      }
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
  val composeBom = platform(libs.androidx.compose.bom)
  implementation(composeBom)
  androidTestImplementation(composeBom)

  // Core Android dependencies
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)

  // Arch Components
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.viewmodel.compose)

  // Compose
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  // Tooling
  debugImplementation(libs.androidx.compose.ui.tooling)
  // Instrumented tests
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)

  // Local tests: jUnit, coroutines, Android runner
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)

  // Instrumented tests: jUnit rules and runners
  androidTestImplementation(libs.androidx.test.core)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.runner)
  androidTestImplementation(libs.androidx.test.espresso.core)

  // Navigation
  implementation(libs.androidx.navigation3.ui)
  implementation(libs.androidx.navigation3.runtime)
  implementation(libs.androidx.lifecycle.viewmodel.navigation3)

  // --- Backend integration stack (offline-first MVVM + Koin) ---
  // DI
  implementation(platform(libs.koin.bom))
  implementation(libs.koin.android)
  implementation(libs.koin.androidx.compose)
  implementation(libs.koin.androidx.workmanager)

  // Networking
  implementation(libs.retrofit)
  implementation(libs.retrofit.converter.kotlinx.serialization)
  implementation(platform(libs.okhttp.bom))
  implementation(libs.okhttp)
  implementation(libs.okhttp.logging.interceptor)
  implementation(libs.kotlinx.serialization.json)
  implementation(libs.kotlinx.datetime)
  implementation(libs.kotlinx.coroutines.android)

  // Persistence
  implementation(libs.androidx.room.runtime)
  implementation(libs.androidx.room.paging)
  ksp(libs.androidx.room.compiler)
  implementation(libs.androidx.datastore.preferences)

  // Background sync + images
  implementation(libs.androidx.work.runtime.ktx)
  implementation(libs.coil.compose)
}
