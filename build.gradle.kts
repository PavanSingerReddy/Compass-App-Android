// Android Gradle Plugin 9 compiles Kotlin itself. Declaring the Kotlin plugin here with
// `apply false` only selects the Kotlin version that AGP uses; it is never applied directly.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
