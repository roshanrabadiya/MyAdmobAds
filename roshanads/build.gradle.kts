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

// PUBLISH_GROUP is set only by the JitPack build. GitHub Packages keeps com.rrr.
group = (findProperty("PUBLISH_GROUP") as String?) ?: "com.rrr"
version = providers.gradleProperty("roshanads.version").get()

android {
    namespace = "com.rrr.roshanads"
    compileSdk = 36

    defaultConfig {
        minSdk = 23

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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

    api(libs.play.services.ads)
    api(libs.user.messaging.platform)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.multidex)

}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])

                groupId = project.group.toString()
                artifactId = "roshanads"
                version = project.version.toString()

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