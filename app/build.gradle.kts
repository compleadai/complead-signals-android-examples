import java.util.Properties

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

plugins {
    id("com.android.application")
}

android {
    namespace = "ai.complead.examples.bank"
    compileSdk = 37
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "ai.complead.examples.bank"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        // 10.0.2.2 is the host machine as seen from the Android emulator.
        buildConfigField("String", "BANK_API_URL", "\"${localProperties.getProperty("bank.api.url", "http://10.0.2.2:5000")}\"")
        buildConfigField("String", "SIGNALS_KEY", "\"${localProperties.getProperty("signals.key", "pk_test_...")}\"")
        buildConfigField("String", "SIGNALS_REGION", "\"${localProperties.getProperty("signals.region", "SANDBOX")}\"")
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation("ai.complead:complead-signals-android:1.0.0")
    implementation("com.squareup.okhttp3:okhttp:5.5.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")

    testImplementation("junit:junit:4.13.2")
    // android.jar only stubs org.json in local unit tests.
    testImplementation("org.json:json:20261213")
    testImplementation("com.squareup.okhttp3:mockwebserver:5.5.1")
}
