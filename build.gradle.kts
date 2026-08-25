plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.ktlint) apply false
}

tasks.register("qualityGate") {
    group = "verification"
    description = "Runs formatting checks, tests, Android lint, and debug/release builds."
    dependsOn(
        ":app:ktlintCheck",
        ":app:testDebugUnitTest",
        ":app:lint",
        ":app:assembleDebug",
        ":app:assembleRelease",
        ":app:assembleDebugAndroidTest",
    )
}
