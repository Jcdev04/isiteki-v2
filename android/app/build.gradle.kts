import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Where the service lives and its public key come from local.properties,
// which never enters the repository.
val local = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun cfg(name: String) = "\"${local.getProperty(name, "")}\""
// The release build uses the cloud: release.* settings, falling back to the plain ones.
fun releaseCfg(name: String) = "\"${local.getProperty("release.$name", local.getProperty(name, ""))}\""

android {
    namespace = "app.isiteki"
    compileSdk = 37

    defaultConfig {
        applicationId = "app.isiteki"
        minSdk = 26
        targetSdk = 37
        versionCode = 17
        versionName = "0.12.0"
        buildConfigField("String", "SUPABASE_URL", cfg("supabase.url"))
        buildConfigField("String", "SUPABASE_ANON_KEY", cfg("supabase.anonKey"))
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", cfg("google.webClientId"))
        buildConfigField("boolean", "PASSWORD_SIGN_IN", "false")
    }
    // The signing key lives outside the repository; its path and password
    // come from local.properties (release.storeFile, release.storePassword).
    val storeFile = local.getProperty("release.storeFile")
    if (storeFile != null) {
        signingConfigs {
            create("release") {
                this.storeFile = file(storeFile)
                storePassword = local.getProperty("release.storePassword")
                keyAlias = local.getProperty("release.keyAlias", "isiteki")
                keyPassword = local.getProperty("release.storePassword")
            }
        }
    }
    buildTypes {
        release {
            if (storeFile != null) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true   // opens a fifth sooner and weighs a third
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            buildConfigField("String", "SUPABASE_URL", releaseCfg("supabase.url"))
            buildConfigField("String", "SUPABASE_ANON_KEY", releaseCfg("supabase.anonKey"))
            buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", releaseCfg("google.webClientId"))
            // Email and password for accounts made by hand, until Google is set up. Off unless asked.
            buildConfigField("boolean", "PASSWORD_SIGN_IN", (local.getProperty("release.passwordSignIn") == "true").toString())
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
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.09.00"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("androidx.credentials:credentials:1.6.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.6.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.2.1")
    // play-services-auth brings an old fragment; the release check refuses it (ActivityResult).
    implementation("androidx.fragment:fragment:1.8.9")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20250517")   // the phone has its own; the tests on the PC need one
}
