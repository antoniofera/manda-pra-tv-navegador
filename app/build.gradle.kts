plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.chaquo.python")
}

android {
    namespace = "org.mandapratv"
    compileSdk = 33

    defaultConfig {
        applicationId = "org.mandapratv"
        minSdk = 24
        targetSdk = 33
        versionCode = 1
        versionName = "1.0"

        // OBRIGATORIO para o Chaquopy: sem abiFilters o build falha.
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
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
}

chaquopy {
    defaultConfig {
        // Python que roda DENTRO do APK.
        version = "3.11"

        // Pacotes Python do servidor (Flask + yt-dlp + pyatv).
        // O Chaquopy instala quase todos os pacotes pure-Python.
        // Se o build falhar so no pyatv, comente a linha do pyatv
        // (veja o README): o app continua funcionando com o IP
        // da TV e o AirPlay direto, que nao precisa do pyatv.
        pip {
            install("flask")
            install("yt-dlp")
            install("pyatv")
        }
    }
    sourceSets {
        getByName("main") {
            srcDir("src/main/python")
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}
