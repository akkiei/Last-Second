plugins {
    id("com.android.application") version "9.5.3"
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0"
}

android {
    namespace = "com.akashshukla.lastsecond"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.akashshukla.lastsecond"
        minSdk = 26
        targetSdk = 36
        versionCode = 5
        versionName = "0.11.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildTypes {
        create("adsTest") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".adstest"
            matchingFallbacks += "debug"
        }
        create("playtest") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
        }
    }
    listOf("debug", "playtest", "release").forEach {
        sourceSets.getByName(it).kotlin.srcDir("src/offline/java")
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    "adsTestImplementation"("com.google.android.gms:play-services-ads:25.6.0")
    "adsTestImplementation"("com.google.android.ump:user-messaging-platform:4.0.0")
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.datastore:datastore-preferences:1.1.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.4")
    implementation(platform("androidx.compose:compose-bom:2025.10.01"))
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    testImplementation("junit:junit:4.13.2")
}
