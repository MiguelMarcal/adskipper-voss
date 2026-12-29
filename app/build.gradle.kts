plugins {
    id("com.android.application")
}

// The signing key is kept outside the repo, in ~/.gradle/gradle.properties.
val keystore = providers.gradleProperty("skiperKeystore").orNull

android {
    namespace = "com.skiper"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.skiper"
        minSdk = 30
        targetSdk = 36
        versionCode = 6
        versionName = "1.5"
    }

    testOptions.unitTests.isIncludeAndroidResources = true

    if (keystore != null) {
        signingConfigs.create("release") {
            storeFile = file(keystore)
            storePassword = providers.gradleProperty("skiperKeystorePassword").get()
            keyAlias = "skiper"
            keyPassword = storePassword
        }
        buildTypes.getByName("release").signingConfig = signingConfigs.getByName("release")
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.18.1")
}
