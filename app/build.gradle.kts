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
        }
        // Stable: the app on Google Play, com.yumelabs.kharcha. Signed with the upload key when the
        // release workflow provides it, otherwise with the preview key (never ship that one).
        release {
            // Not shrunk yet: R8 rules get added once the app is tested on real phones.
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("upload") ?: signingConfigs.getByName("preview")
        }
        // Dev: the same code as Stable, as its own app (com.yumelabs.kharcha.dev, "Kharcha Dev",
        // amber icon from app/src/dev/res) so it installs next to Stable.
        create("dev") {
            initWith(getByName("release"))
            applicationIdSuffix = ".dev"
            signingConfig = signingConfigs.getByName("preview")
            matchingFallbacks += "release"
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

    // Plain tests that run in the cloud build (app/src/test): old backups must still open.
    testImplementation(libs.junit)

    // On-device walkthrough test (app/src/androidTest): opens every screen and saves screenshots.
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.uiautomator)
}
