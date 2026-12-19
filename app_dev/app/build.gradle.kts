import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

android {
    namespace = "com.englishapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.englishapp"
        minSdk = 29
        targetSdk = 33
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

// vocabulary_backup.sqlite is the active dictionary DB (renamed from vocabulary.sqlite). It is
// produced by the Python pipeline in ../db_building and is too large to duplicate into app/src.
val vocabularyDb = rootProject.layout.projectDirectory.file("../db_building/dataset/vocabulary_backup.sqlite")
val copyVocabularyDb = tasks.register<Copy>("copyVocabularyDb") {
    from(vocabularyDb) { rename { "vocabulary.sqlite" } }
    into(layout.buildDirectory.dir("generatedAssets"))
}

val grammarDb = rootProject.layout.projectDirectory.file("../db_building/dataset/grammar.sqlite")
val copyGrammarDb = tasks.register<Copy>("copyGrammarDb") {
    from(grammarDb) { rename { "grammar.sqlite" } }
    into(layout.buildDirectory.dir("generatedAssets"))
}

android.sourceSets["main"].assets.srcDir(layout.buildDirectory.dir("generatedAssets"))
tasks.named("preBuild") {
    dependsOn(copyVocabularyDb, copyGrammarDb)
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)

    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
