import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.android.library)
  alias(libs.plugins.android.lint)
  alias(libs.plugins.compose)
  alias(libs.plugins.kotlin.composeCompiler)
  alias(libs.plugins.dokka)
  alias(libs.plugins.mavenPublish)
}

mavenPublishing {
  pom {
    name = "Regional Preferences Compose"
    description = "Compose Multiplatform helpers for observing OS-level regional preferences."
  }
}

kotlin {
  explicitApi()
  jvmToolchain(libs.versions.java.toolchain.get().toInt())

  @OptIn(ExperimentalAbiValidation::class)
  abiValidation {
    keepLocallyUnsupportedTargets.set(true)
    filters { exclude { byNames.add("**.ComposableSingletons**") } }
  }

  @Suppress("UnstableApiUsage")
  android {
    namespace = "dev.sargunv.regionalpreferences.compose"
    minSdk = libs.versions.android.minSdk.get().toInt()
    compileSdk {
      version =
        release(libs.versions.android.compileSdk.get().toInt()) {
          minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    withHostTestBuilder {}.configure {}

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
    listOf(appleMain, iosMain, iosArm64Main, iosSimulatorArm64Main, macosMain, macosArm64Main)
      .forEach { it { languageSettings { optIn("kotlinx.cinterop.ExperimentalForeignApi") } } }

    commonMain.dependencies {
      api(projects.core)
      implementation(libs.jetbrains.compose.runtime)
      implementation(libs.jetbrains.compose.ui)
    }

    commonTest.dependencies { implementation(kotlin("test")) }
  }
}
