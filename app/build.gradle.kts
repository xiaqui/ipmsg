plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.xiaqui.ipmsg"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.xiaqui.ipmsg"
        minSdk = 23
        targetSdk = 35
        versionCode = 7
        versionName = "0.6.0"
        manifestPlaceholders["appLabel"] = "IP Messenger"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.all { it.testLogging.exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL }
    }
    lint { abortOnError = true; checkReleaseBuilds = true }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.13")
}

