plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.spendwise"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.spendwise"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    // layout chia theo chuc nang: res/layouts/<chuc nang>/layout
    sourceSets {
        getByName("main") {
            listOf("auth", "home", "category", "budget", "report").forEach {
                res.directories.add("src/main/res/layouts/$it")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.cardview)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}