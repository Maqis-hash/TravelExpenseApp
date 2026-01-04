// 项目级 build.gradle 文件
buildscript {
    extra.apply {
        set("compose_ui_version", "1.6.0")
        set("kotlin_version", "1.9.21")
        set("agp_version", "8.1.4")
        set("room_version", "2.6.1")
        set("mlkit_version", "16.0.0")
    }
    dependencies {
        classpath("com.android.tools.build:gradle:${rootProject.extra["agp_version"]}")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:${rootProject.extra["kotlin_version"]}")
        classpath("com.google.gms:google-services:4.4.0")
        classpath("com.google.android.gms:oss-licenses-plugin:0.10.6")
    }
}

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    id("com.android.application") version "8.1.4" apply false
    id("com.android.library") version "8.1.4" apply false
    id("org.jetbrains.kotlin.android") version "1.9.21" apply false
}

allprojects {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}