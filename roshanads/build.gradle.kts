import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.maven.publish)
}

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(FileInputStream(localPropertiesFile))
}

android {
    namespace = "com.rrr.roshanads"
    compileSdk = 36

    defaultConfig {
        minSdk = 23

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    publishing {
        singleVariant("release") {}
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
        viewBinding = true
    }

    defaultConfig {
        multiDexEnabled = true
    }

    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation(libs.play.services.ads)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.user.messaging.platform)
    implementation(libs.androidx.multidex)

}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])

                groupId = "com.rrr"
                artifactId = "roshanads"
                version = "1.1.0"

                pom {
                    name.set("Admob Ads")
                    description.set("An Android library for AdMob integration")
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

tasks.register("testCredentials") {
    doLast {
        val user = localProperties.getProperty("gpr.user")
        val token = localProperties.getProperty("gpr.token")
        println("User found: ${user != null} - Value: $user")
        println("Token found: ${token != null} - Length: ${token?.length}")
    }
}