plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.org.jetbrains.kotlin.plugin.compose)
}

android {
    namespace = "com.nayra.rappeler"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.nayra.rappeler"
        minSdk = 27
        targetSdk = 36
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        // viewBinding = true // Remove or comment out if not using ViewBinding with Compose
    }
    composeOptions {
        // Reference the version from libs.versions.toml
        kotlinCompilerExtensionVersion = libs.versions.kotlinCompilerExtensionVersion.get()
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    // implementation(libs.androidx.appcompat) // Commonly replaced by Compose Material components
    implementation(libs.material) // This is for XML Material Design Components, use androidx.compose.material3 for Compose
    // implementation(libs.androidx.constraintlayout) // Typically not needed with Compose's layout system
    // implementation(libs.androidx.navigation.fragment.ktx) // For fragment-based navigation, consider Compose Navigation
    // implementation(libs.androidx.navigation.ui.ktx) // Also for fragment-based navigation

    // Jetpack Compose dependencies
    // Import the Compose BOM
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics) // Good to include explicitly
    implementation(libs.androidx.compose.material3) // For Material Design 3 components
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.activity.compose) // For setContent {}
    implementation(libs.androidx.lifecycle.runtime.ktx) // For lifecycle-aware components, useful with Compose
    implementation(libs.androidx.navigation.compose)
    // Debug implementation for Compose tooling (Preview, Inspection)
    debugImplementation(libs.androidx.compose.ui.tooling)
    // debugImplementation(libs.androidx.compose.ui.test.manifest) // Add if you have this alias and need it for testing
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    // TestImplementation
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core) // Keep if you have existing Espresso tests or for specific needs

    // AndroidTestImplementation for Compose (ensure you have these aliases in libs.versions.toml)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    //androidTestImplementation(libs.androidx.compose.ui.test.junit4) // Add if you have this alias
}
