plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.geely.watch"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.geely.watch"
        minSdk = 30
        targetSdk = 35
        versionCode = 2
        versionName = "0.2.0"
    }
    flavorDimensions += "device"
    productFlavors {
        create("watch") {
            dimension = "device"
            applicationIdSuffix = ".watch"
            versionNameSuffix = "-watch"
        }
        create("phone") {
            dimension = "device"
            applicationIdSuffix = ".phone"
            versionNameSuffix = "-phone"
        }
    }

    packaging {
        jniLibs {
            useLegacyPackaging = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    testImplementation("junit:junit:4.13.2")
}


val verifyVehicleNativeLibrary by tasks.registering {
    val nativeLibrary = layout.projectDirectory.file("src/main/jniLibs/arm64-v8a/libvehicle_native.so")
    doLast {
        val library = nativeLibrary.asFile
        check(library.isFile) {
            "Missing app/src/main/jniLibs/arm64-v8a/libvehicle_native.so; refusing to build an APK that cannot initialize the Geely native bridge."
        }
        check(library.length() > 1_000_000L) { "Bundled vehicle_native.so is unexpectedly small." }
        library.inputStream().use { input ->
            val header = ByteArray(20)
            check(input.read(header) == header.size) { "Cannot read ELF header from vehicle_native.so." }
            check(header[0] == 0x7f.toByte() && header[1] == 0x45.toByte() &&
                header[2] == 0x4c.toByte() && header[3] == 0x46.toByte()) { "vehicle_native.so is not an ELF binary." }
            check(header[4] == 2.toByte()) { "vehicle_native.so is not ELF64." }
            check(header[5] == 1.toByte()) { "vehicle_native.so must use little-endian ELF." }
            val machine = (header[18].toInt() and 0xff) or ((header[19].toInt() and 0xff) shl 8)
            check(machine == 183) { "vehicle_native.so must target AArch64 (ELF machine 183)." }
        }
    }
}
tasks.named("preBuild").configure { dependsOn(verifyVehicleNativeLibrary) }
