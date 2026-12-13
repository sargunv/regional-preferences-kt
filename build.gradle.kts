import org.gradle.api.tasks.testing.AbstractTestTask
import org.gradle.api.tasks.testing.Test
import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.android.library)
  alias(libs.plugins.android.lint)
  alias(libs.plugins.dokka)
  alias(libs.plugins.mavenPublish)
}

group = "dev.sargunv.regional-preferences"

version = providers.gradleProperty("regionalPreferencesVersion").get()

dokka {
  dokkaSourceSets {
    configureEach {
      sourceLink {
        // Dokka appends the source path with a leading slash.
        val sourceRef = providers.gradleProperty("regionalPreferencesSourceRef").get()
        remoteUrl("https://github.com/sargunv/regional-preferences-kt/tree/$sourceRef")
        localDirectory = rootDir
      }
    }
  }
}

mavenPublishing {
  if (providers.gradleProperty("signingInMemoryKey").isPresent) {
    signAllPublications()
  }

  pom {
    name = "Regional Preferences"
    description = "Kotlin Multiplatform library for reading OS-level regional preferences."
  }
}

kotlin {
  explicitApi()
  jvmToolchain(libs.versions.java.toolchain.get().toInt())

  @OptIn(ExperimentalAbiValidation::class) abiValidation { keepLocallyUnsupportedTargets.set(true) }

  @Suppress("UnstableApiUsage")
  android {
    namespace = "dev.sargunv.regionalpreferences"
    minSdk = libs.versions.android.minSdk.get().toInt()
    compileSdk {
      version =
        release(libs.versions.android.compileSdk.get().toInt()) {
          minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    withHostTestBuilder {}.configure { isIncludeAndroidResources = true }

    compilations.configureEach {
      compileTaskProvider.configure {
        compilerOptions {
          jvmTarget = JvmTarget.valueOf("JVM_${libs.versions.java.androidTarget.get()}")
        }
      }
    }
  }

  jvm {
    compilerOptions {
      jvmTarget = JvmTarget.valueOf("JVM_${libs.versions.java.desktopTarget.get()}")
    }
  }

  iosArm64()
  iosSimulatorArm64()
  macosArm64()

  linuxX64()
  linuxArm64()
  mingwX64()

  js {
    useEsModules()
    browser()
    nodejs()
  }

  @OptIn(ExperimentalWasmDsl::class)
  wasmJs {
    browser()
    nodejs()
  }

  applyDefaultHierarchyTemplate()

  sourceSets {
    listOf(webMain, jsMain, wasmJsMain, jsTest, wasmJsTest).forEach {
      it { languageSettings { optIn("kotlin.js.ExperimentalWasmJsInterop") } }
    }

    listOf(
        appleMain,
        iosMain,
        iosArm64Main,
        iosSimulatorArm64Main,
        macosMain,
        macosArm64Main,
        linuxMain,
        linuxX64Main,
        linuxArm64Main,
        mingwMain,
        mingwX64Main,
      )
      .forEach { it { languageSettings { optIn("kotlinx.cinterop.ExperimentalForeignApi") } } }

    androidMain.dependencies {
      implementation(libs.androidx.core)
      implementation(libs.androidx.startup)
    }

    commonTest.dependencies { implementation(kotlin("test")) }

    getByName("androidHostTest").dependencies { implementation(libs.robolectric) }
  }
}

val nativeAccessJvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
val robolectricJvmArgs =
  listOf(
    "--add-opens=java.base/java.lang=ALL-UNNAMED",
    "--add-opens=java.base/java.util=ALL-UNNAMED",
    "--add-opens=java.base/java.io=ALL-UNNAMED",
    "--add-opens=java.base/java.net=ALL-UNNAMED",
    "--add-opens=java.base/java.security=ALL-UNNAMED",
    "--add-opens=java.base/java.text=ALL-UNNAMED",
    "--add-opens=java.base/jdk.internal.access=ALL-UNNAMED",
    "--add-opens=java.desktop/java.awt.font=ALL-UNNAMED",
    "--add-opens=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED",
  )

tasks.withType<KotlinCompilationTask<*>>().configureEach {
  compilerOptions { allWarningsAsErrors = true }
}

tasks
  .matching {
    it.name in
      setOf(
        "compileAppleMainKotlinMetadata",
        "compileIosMainKotlinMetadata",
        "compileMacosMainKotlinMetadata",
      )
  }
  .withType<KotlinCompilationTask<*>>()
  .configureEach { compilerOptions { allWarningsAsErrors = false } }

tasks.withType<AbstractTestTask>().configureEach {
  failOnNoDiscoveredTests = false
  testLogging { exceptionFormat = TestExceptionFormat.FULL }
}

tasks.withType<Test>().configureEach {
  if (name.startsWith("jvm")) jvmArgs(nativeAccessJvmArgs)
  if (name.contains("AndroidHostTest")) {
    jvmArgs(nativeAccessJvmArgs)
    jvmArgs(robolectricJvmArgs)
  }
}
