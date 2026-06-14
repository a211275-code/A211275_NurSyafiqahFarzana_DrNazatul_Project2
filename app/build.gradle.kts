


plugins {

    id("com.android.application")

    id("org.jetbrains.kotlin.android")

    id("com.google.devtools.ksp") version "2.3.2"

    id("org.jetbrains.kotlin.plugin.compose")

    id("com.google.gms.google-services")

}



android {

    compileSdk = 35



    defaultConfig {

        applicationId = "com.example.a211275_nursyafiqahfarzana_drnazatul_lab04"

        minSdk = 24

        targetSdk = 35

        versionCode = 1

        versionName = "1.0"



        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        vectorDrawables {

            useSupportLibrary = true

        }

    }



    buildTypes {

        release {

            isMinifyEnabled = false

            proguardFiles(

                getDefaultProguardFile("proguard-android-optimize.txt"),

                "proguard-rules.pro"

            )

        }

    }

    compileOptions {

        sourceCompatibility = JavaVersion.VERSION_17

        targetCompatibility = JavaVersion.VERSION_17

    }

    kotlinOptions {

        jvmTarget = "17"

    }

    buildFeatures {

        compose = true

    }

    packaging {

        resources {

            excludes += "/META-INF/{AL2.0,LGPL2.1}"

        }

    }

    namespace = "com.example.a211275_nursyafiqahfarzana_drnazatul_lab04"

}



dependencies {

// Import the Compose BOM

    implementation(platform("androidx.compose:compose-bom:2024.11.00"))

    implementation("androidx.activity:activity-compose:1.9.3")

    implementation("androidx.compose.material3:material3")

    implementation("androidx.compose.ui:ui")

    implementation("androidx.compose.ui:ui-tooling")

    implementation("androidx.compose.ui:ui-tooling-preview")

    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")

    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    implementation("androidx.navigation:navigation-compose:2.8.4")



//Room

    implementation("androidx.room:room-runtime:2.7.0")
    implementation("androidx.core:core-ktx:1.15.0")
    ksp("androidx.room:room-compiler:2.7.0") // This fixes the 'jvm signature V' crash!
    implementation("androidx.room:room-ktx:2.7.0")
    testImplementation("androidx.room:room-testing:2.7.0")

    // Firebase Core & Cloud Firestore
    implementation(platform("com.google.firebase:firebase-bom:34.14.1"))
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-analytics")
    // Retrofit REST API Engine + JSON Parser
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // Hardware Sensor Integration Layer (GPS Position Provider)
    implementation("com.google.android.gms:play-services-location:21.3.0")

// Testing

    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")

    androidTestImplementation("androidx.test.ext:junit:1.2.1")

}

