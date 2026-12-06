import org.gradle.api.tasks.testing.AbstractTestTask
import org.gradle.api.tasks.testing.Test
import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

plugins {
  alias(libs.plugins.kotlin.multiplatform) apply false
  alias(libs.plugins.android.library) apply false
  alias(libs.plugins.android.lint) apply false
  alias(libs.plugins.compose) apply false
  alias(libs.plugins.kotlin.composeCompiler) apply false
  alias(libs.plugins.dokka) apply false
  alias(libs.plugins.mavenPublish) apply false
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

subprojects {
  group = providers.gradleProperty("GROUP").get()
  version = providers.gradleProperty("VERSION_NAME").get()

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
}
