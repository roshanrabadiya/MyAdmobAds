import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.maven.publish)
}

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(FileInputStream(localPropertiesFile))
}

// PUBLISH_GROUP is set only by the JitPack build. GitHub Packages keeps com.rrr.
group = (findProperty("PUBLISH_GROUP") as String?) ?: "com.rrr"
version = providers.gradleProperty("roshanads.version").get()

android {
    namespace = "com.rrr.roshanads.compose"
    compileSdk = 36

    defaultConfig {
        minSdk = 23
        consumerProguardFiles("consumer-rules.pro")
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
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

    buildFeatures {
        compose = true
    }

    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    api(project(":roshanads"))
    // Explicit versions so the published POM resolves in other apps without a Compose BOM.
    api("androidx.compose.ui:ui:1.10.0")
    api("androidx.compose.foundation:foundation:1.10.0")
    api(libs.androidx.lifecycle.runtime.compose)
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                groupId = project.group.toString()
                artifactId = "roshanads-compose"
                version = project.version.toString()

                pom {
                    name.set("Admob Ads Compose")
                    description.set("Jetpack Compose wrappers for the Roshan AdMob library")
                    url.set("https://github.com/roshanrabadiya/MyAdmobAds")
                    licenses {
                        license {
                            name.set("The Apache License, Version 2.0")
                            url.set("http://www.apache.org/licenses/LICENSE-2.0.txt")
                        }
                    }
                    developers {
                        developer {
                            id.set("roshanrabadiya")
                            name.set("Roshan Rabadiya")
                            email.set("roshanrabadiya812@gmail.com")
                        }
                    }
                    scm {
                        connection.set("scm:git:git://github.com/roshanrabadiya/MyAdmobAds.git")
                        developerConnection.set("scm:git:ssh://github.com/roshanrabadiya/MyAdmobAds.git")
                        url.set("https://github.com/roshanrabadiya/MyAdmobAds")
                    }
                }
            }
        }
        repositories {
            maven {
                name = "GitHubPackages"
                url = uri("https://maven.pkg.github.com/roshanrabadiya/MyAdmobAds")
                credentials {
                    username = localProperties.getProperty("gpr.user") ?: System.getenv("GPR_USER")
                    password = localProperties.getProperty("gpr.token") ?: System.getenv("GPR_TOKEN")
                }
            }
        }
    }
}
