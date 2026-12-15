import groovy.json.JsonSlurper

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// The cloud build passes the version (.github/scripts/version.sh) and, for a stable release,
// the Play upload key. A build made anywhere else gets version code 1 and the preview key.
fun env(name: String, default: String): String = (System.getenv(name) ?: default).trim()

// A file path. Set only by .github/workflows/release.yml, from the secret KHARCHA_KEYSTORE_BASE64.
val uploadKeystore = env("KHARCHA_KEYSTORE", "")

// Mandli (shared groups) needs a Firebase project. Its settings are read from
// app/google-services.json, the file Firebase Console gives for the project (it is not a secret:
// every app carries these values). Without the file the app still builds, and Mandli says it is
// not set up. Google's own Gradle plugin is not used, because it fails the build when the file
// is missing.
val firebaseNames = listOf("FIREBASE_PROJECT", "FIREBASE_APP", "FIREBASE_KEY", "GOOGLE_WEB_CLIENT")

@Suppress("UNCHECKED_CAST")
fun firebaseFor(packageName: String): Map<String, String> {
    val source = file("google-services.json")
    if (!source.exists()) return emptyMap()
    val root = JsonSlurper().parse(source) as? Map<String, Any?> ?: return emptyMap()
    val project = (root["project_info"] as? Map<String, Any?>)?.get("project_id") as? String ?: return emptyMap()
    val clients = root["client"] as? List<Map<String, Any?>> ?: return emptyMap()
    val client = clients.firstOrNull { entry ->
        val info = entry["client_info"] as? Map<String, Any?>
        (info?.get("android_client_info") as? Map<String, Any?>)?.get("package_name") == packageName
    } ?: return emptyMap()
    val appId = (client["client_info"] as? Map<String, Any?>)?.get("mobilesdk_app_id") as? String ?: return emptyMap()
    val key = (client["api_key"] as? List<Map<String, Any?>>)?.firstOrNull()?.get("current_key") as? String ?: return emptyMap()
    // The "web" client (type 3) is the one Google sign-in asks for, whichever app it is listed under.
    val web = clients
        .flatMap { entry -> (entry["oauth_client"] as? List<Map<String, Any?>>).orEmpty() }
        .firstOrNull { (it["client_type"] as? Number)?.toInt() == 3 }
        ?.get("client_id") as? String ?: ""
    return mapOf("FIREBASE_PROJECT" to project, "FIREBASE_APP" to appId, "FIREBASE_KEY" to key, "GOOGLE_WEB_CLIENT" to web)
}

android {
    namespace = "com.kharcha.app"
    compileSdk = 37

    defaultConfig {
        // The id on Google Play. The code's package (namespace, above) stays com.kharcha.app:
        // that id was already taken on Play, and the two do not have to match.
        applicationId = "com.yumelabs.kharcha"
        minSdk = 26
        targetSdk = 36
        versionCode = env("KHARCHA_VERSION_CODE", "1").toInt()
        versionName = env("KHARCHA_VERSION_NAME", "0.0.0-local")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        // A throwaway key that lives in the repo so every Dev build has the SAME signature.
        // That lets a new Dev APK install over the old one. It is NOT the Play key.
        create("preview") {
            storeFile = rootProject.file("keystore/kharcha-preview.p12")
            storePassword = "kharchapreview"
            keyAlias = "kharchapreview"
            keyPassword = "kharchapreview"
            storeType = "pkcs12"
        }
        // The Play upload key. It is never in the repo: the release workflow writes it to a
        // temporary file and passes the path and passwords in the environment.
        if (uploadKeystore.isNotEmpty()) {
            create("upload") {
                storeFile = file(uploadKeystore)
                storePassword = env("KHARCHA_STORE_PASSWORD", "")
                keyAlias = env("KHARCHA_KEY_ALIAS", "")
                keyPassword = env("KHARCHA_KEY_PASSWORD", "")
            }
        }
    }

    buildTypes {
        // Only for the walkthrough robot (app/src/androidTest). Not a channel.
        debug {
            signingConfig = signingConfigs.getByName("preview")
            val firebase = firebaseFor("com.yumelabs.kharcha")
            firebaseNames.forEach { buildConfigField("String", it, "\"${firebase[it].orEmpty()}\"") }
        }
        // Stable: the app on Google Play, com.yumelabs.kharcha. Signed with the upload key when the
        // release workflow provides it, otherwise with the preview key (never ship that one).
        release {
            // Not shrunk yet: R8 rules get added once the app is tested on real phones.
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("upload") ?: signingConfigs.getByName("preview")
            val firebase = firebaseFor("com.yumelabs.kharcha")
            firebaseNames.forEach { buildConfigField("String", it, "\"${firebase[it].orEmpty()}\"") }
        }
        // Dev: the same code as Stable, as its own app (com.yumelabs.kharcha.dev, "Kharcha Dev",
        // amber icon from app/src/dev/res) so it installs next to Stable.
        create("dev") {
            initWith(getByName("release"))
            applicationIdSuffix = ".dev"
            signingConfig = signingConfigs.getByName("preview")
            matchingFallbacks += "release"
            // Dev is its own app to Firebase too: it needs its own entry in google-services.json.
            val firebase = firebaseFor("com.yumelabs.kharcha.dev")
            firebaseNames.forEach { buildConfigField("String", it, "\"${firebase[it].orEmpty()}\"") }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.foundation)
    implementation(libs.compose.animation)
    implementation(libs.compose.material3)
    implementation(libs.androidx.graphics.shapes)
    debugImplementation(libs.compose.ui.tooling)

    implementation(libs.kotlinx.coroutines.android)
    // The whole data file, backups and shared sheets are JSON written with this.
    implementation(libs.kotlinx.serialization.json)

    // Mandli, the shared groups. This is the only part of the app that has an account and a server.
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    // "Continue with Google": Android's own account picker.
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play)
    implementation(libs.googleid)
    // Joining by QR: Google Play services' scanner (no camera permission) and a library that draws the code.
    implementation(libs.play.code.scanner)
    implementation(libs.zxing.core)

    // Plain tests that run in the cloud build (app/src/test): old backups must still open.
    testImplementation(libs.junit)

    // On-device walkthrough test (app/src/androidTest): opens every screen and saves screenshots.
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.uiautomator)
}
