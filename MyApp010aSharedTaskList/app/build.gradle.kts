plugins {
    alias(libs.plugins.android.application)
    // zapne Google Services plugin pro tuto aplikaci (čte google-services.json)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.example.myapp010asharedtasklist"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.myapp010asharedtasklist"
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures{
        viewBinding = true
    }
}



dependencies {
    // Firebase BoM určuje verze všech Firebase knihoven, Firestore pak bez verze
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.firestore)

    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}