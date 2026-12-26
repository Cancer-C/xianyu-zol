import java.io.File
import java.net.URI
import java.util.zip.ZipFile

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.sable.xianyuzol.xposed"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.sable.xianyuzol.xposed"
        minSdk = 26
        targetSdk = 34
        versionCode = 10
        versionName = "2.6.2-api102"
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

    packaging {
        resources {
            merges += "META-INF/xposed/*"
        }
    }
}

val libxposedApiJar = layout.projectDirectory.file("libs/libxposed-api-102.0.0.jar").asFile

val ensureLibxposedApiJar by tasks.registering {
    outputs.file(libxposedApiJar)
    doLast {
        if (libxposedApiJar.exists() && libxposedApiJar.length() > 1000L) {
            return@doLast
        }
        libxposedApiJar.parentFile.mkdirs()
        val aarUrl = "https://repo1.maven.org/maven2/io/github/libxposed/api/102.0.0/api-102.0.0.aar"
        val tmpAar = File.createTempFile("libxposed-api-102", ".aar")
        try {
            URI(aarUrl).toURL().openStream().use { input ->
                tmpAar.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            ZipFile(tmpAar).use { zip ->
                val entry = zip.getEntry("classes.jar")
                    ?: error("classes.jar not found in api-102.0.0.aar")
                zip.getInputStream(entry).use { input ->
                    libxposedApiJar.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }
        } finally {
            tmpAar.delete()
        }
    }
}

tasks.named("preBuild") {
    dependsOn(ensureLibxposedApiJar)
}

dependencies {
    compileOnly(files(libxposedApiJar))
}
