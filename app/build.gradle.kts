plugins {
    id("com.android.application") version "9.5.3"
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0"
}

val offlineOnly = providers.gradleProperty("offlineOnly").orNull?.toBooleanStrict() ?: false
val leaderboardEnabled = providers.gradleProperty("leaderboardEnabled").orNull?.toBooleanStrict() ?: true
val gamesProject = if (offlineOnly) null else providers.gradleProperty("playGamesProjectId").orNull?.trim()
if (gamesProject != null) {
    require(gamesProject.matches(Regex("[1-9][0-9]+"))) {
        "playGamesProjectId must be the numeric Play Games Services project ID"
    }
}
val classicBoard = if (offlineOnly || !leaderboardEnabled) null else providers.gradleProperty("classicLeaderboardId").orNull?.trim()
if (classicBoard != null) {
    require(gamesProject != null && classicBoard.matches(Regex("[a-zA-Z0-9_-]+"))) {
        "Set playGamesProjectId and the Classic leaderboard resource ID from Play Console"
    }
}
val gamesBuilds = listOf("debug", "playtest", "release")

val sampleAdMobApp = "ca-app-pub-3940256099942544~3347511713"
val sampleRewardedAd = "ca-app-pub-3940256099942544/5224354917"
val adsEnabled = !offlineOnly && (providers.gradleProperty("adsEnabled").orNull?.toBooleanStrict() ?: false)
val adMobApp = providers.gradleProperty("adMobAppId").orNull?.trim() ?: sampleAdMobApp
val rewardedAd = providers.gradleProperty("adMobRewardedId").orNull?.trim() ?: sampleRewardedAd
val testAds = providers.gradleProperty("adMobTestAds").orNull?.toBooleanStrict() ?: true
if (adsEnabled) {
    require(adMobApp.matches(Regex("ca-app-pub-[0-9]{16}~[0-9]+"))) { "adMobAppId must be an AdMob app ID (contains ~)" }
    require(rewardedAd.matches(Regex("ca-app-pub-[0-9]{16}/[0-9]+"))) { "adMobRewardedId must be an ad unit ID (contains /)" }
    require(testAds || (adMobApp != sampleAdMobApp && rewardedAd != sampleRewardedAd &&
        adMobApp.substringBefore('~') == rewardedAd.substringBefore('/'))) {
        "Live ads need your own adMobAppId and adMobRewardedId from the same AdMob account"
    }
}
val adsBuilds = if (adsEnabled) gamesBuilds + "adsTest" else listOf("adsTest")

android {
    namespace = "com.akkiei.lastsecond"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.akkiei.lastsecond"
        minSdk = 26
        targetSdk = 36
        versionCode = 13
        versionName = "0.17.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildTypes {
        // Separate ID so debug can sit beside the Play install. Google sign-in needs its own credential for this ID.
        getByName("debug") { applicationIdSuffix = ".debug" }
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
    for (variant in gamesBuilds) {
        val sources = sourceSets.getByName(variant)
        if (gamesProject != null) {
            sources.kotlin.directories.add("src/playGames/java")
            buildTypes.getByName(variant).buildConfigField("String", "CLASSIC_BOARD_ID", "\"${classicBoard.orEmpty()}\"")
            sources.manifest.srcFile("src/playGames/AndroidManifest.xml")
            buildTypes.getByName(variant).resValue("string", "game_services_project_id", gamesProject)
        } else {
            sources.kotlin.directories.add("src/noGames/java")
        }
    }
    sourceSets.getByName("adsTest").kotlin.directories.add("src/noGames/java")
    for (variant in gamesBuilds + "adsTest") {
        val hasAds = variant in adsBuilds
        val liveAds = variant == "release" && !testAds
        sourceSets.getByName(variant).kotlin.directories.add(if (hasAds) "src/ads/java" else "src/offline/java")
        buildTypes.getByName(variant) {
            buildConfigField("boolean", "ADS_ENABLED", hasAds.toString())
            if (hasAds) {
                buildConfigField("String", "REWARDED_AD_ID", "\"${if (liveAds) rewardedAd else sampleRewardedAd}\"")
                manifestPlaceholders["adMobAppId"] = if (variant != "adsTest") adMobApp else sampleAdMobApp
            }
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
    }
}

androidComponents {
    onVariants { variant ->
        if (variant.buildType in adsBuilds) {
            variant.sources.manifests.addStaticManifestFile("src/ads/AndroidManifest.xml")
        }
    }
}

dependencies {
    if (gamesProject != null) {
        for (variant in gamesBuilds) {
            add("${variant}Implementation", "com.google.android.gms:play-services-games-v2:22.1.0")
        }
    }
    for (variant in adsBuilds) {
        add("${variant}Implementation", "com.google.android.gms:play-services-ads:25.6.0")
        add("${variant}Implementation", "com.google.android.ump:user-messaging-platform:4.0.0")
    }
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
