plugins {
    kotlin("plugin.serialization") version "2.0.21"
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.protobuf") version "0.9.3"

}

android {
    namespace = "no.uio.ifi.in2000.team11.kystklar"
    compileSdk = 35

    defaultConfig {
        applicationId = "no.uio.ifi.in2000.team11.kystklar"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        // Load secrets from local.properties
        val properties = java.util.Properties()
        val localPropertiesFile = rootProject.file("local.properties")
        if (localPropertiesFile.exists()) {
            properties.load(localPropertiesFile.inputStream())
        }
        
        // Add as BuildConfig fields
        buildConfigField("String", "BARENTSWATCH_CLIENT_ID", "\"${properties.getProperty("barentswatch.clientId", "")}\"")
        buildConfigField("String", "BARENTSWATCH_CLIENT_SECRET", "\"${properties.getProperty("barentswatch.clientSecret", "")}\"")
        
        // Add as resources value for Mapbox
        resValue("string", "mapbox_access_token", properties.getProperty("mapbox.token", ""))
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
        buildConfig = true
    }
    packaging {
        resources {
            pickFirsts.add("google/protobuf/empty.proto")
            pickFirsts.add("google/protobuf/**")
            pickFirsts.add("META-INF/third-party-licenses/erddap/COHORT_LICENSE")
            pickFirsts.add("META-INF/third-party-licenses/**")
            pickFirsts.add("META-INF/LICENSE*")
            pickFirsts.add("META-INF/NOTICE*")
            pickFirsts.add("META-INF/DEPENDENCIES")
        }
    }
}
//Proto Plugin
protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:4.30.2"
    }
    generateProtoTasks {
        all().forEach { task ->
            task.builtins {
                create("java") {
                }
            }
        }
    }
}


dependencies {
    // Ktor
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.gson)
    implementation(libs.ktor.client.android)
    implementation(libs.ktor.client.logging)
    implementation(libs.ktor.serialization.gson)

    // Navigation
    implementation(libs.androidx.navigation.compose)

    // Async Images
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    implementation(libs.androidx.preference.ktx)
    implementation(libs.androidx.runtime.livedata)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.datastore.core.android)
    implementation(libs.androidx.runtime.livedata)
    implementation(libs.play.services.location)
    implementation(libs.core)
    implementation(libs.core.ktx)
    implementation(libs.kotlinx.coroutines.play.services)

    testImplementation(libs.junit)
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.kotlin)
    testImplementation(libs.robolectric)
    testImplementation(libs.junit)
    testImplementation(libs.androidx.core)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    // Retrifit HTTP req
    implementation(libs.retrofit)
    implementation(libs.converter.gson)

    // OSMdroid map
    implementation(libs.osmdroid.android)
    implementation(libs.osmdroid.bonuspack)

    //Proto DataStore
    implementation(libs.androidx.datastore)
    implementation(libs.protobuf.java)

    //SVG Coil for Icons
    implementation(libs.coil.kt.coil.compose)
    implementation(libs.coil.svg)

    // NetCDF dependencies
    implementation(libs.cdm.core)
    implementation(libs.grib)
    implementation(libs.netcdf4)
    implementation(libs.httpservices)

    // For AIS
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.logging.interceptor)
    implementation(libs.androidx.appcompat)
}