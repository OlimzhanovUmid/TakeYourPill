import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.kotlinx.serialization)
    alias(libs.plugins.room)
    alias(libs.plugins.ksp)
}

kotlin {
    iosArm64()
    iosSimulatorArm64()

    compilerOptions {
        // Required for Room KMP: allow expect/actual classes in commonMain
        // where KSP generates the actual implementation in the same module.
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.bundles.compose)
            api(compose.materialIconsExtended)
            implementation(libs.bundles.androidx)
            implementation(libs.bundles.kermit)
            implementation(libs.bundles.koin)
            implementation(libs.bundles.kotlinx)
            implementation(libs.bundles.kSafe)

            implementation(libs.room.runtime)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.compose.ui.test)
            implementation(libs.kotlinx.coroutines.test)
        }

        androidMain.dependencies {
            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.koin.android)
        }
    }

    targets
        .withType<KotlinNativeTarget>()
        .matching { it.konanTarget.family.isAppleFamily }
        .configureEach {
            binaries {
                framework {
                    baseName = "SharedUI"
                    isStatic = true
                }
            }
        }

    android {
        namespace = "com.uolimzhanov.takeyourpill"
        compileSdk = 36
        minSdk = 29
        androidResources { enable = true }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.ui.tooling)
    with(libs.room.compiler) {
        add("kspAndroid", this)
        add("kspIosArm64", this)
        add("kspIosSimulatorArm64", this)
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    ksp(libs.koin.ksp.compiler)
    // Room compiler runs per-platform only (kspAndroid/kspIos already declared above).
    // Do NOT add to kspCommonMainMetadata to avoid expect/actual-in-same-module errors.
}

fun DependencyHandlerScope.ksp(provider: Provider<MinimalExternalModuleDependency>) {
    add("kspCommonMainMetadata", provider)
    add("kspAndroid", provider)
    add("kspIosArm64", provider)
    add("kspIosSimulatorArm64", provider)
}
