plugins {
    alias(libs.plugins.runewords.jvm.library)
}

dependencies {
    api(libs.junit.jupiter.api)
    api(libs.kotlinx.coroutines.test)
}
