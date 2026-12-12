repositories {
    google()
    gradlePluginPortal()
}

plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.android.gradle.plugin)
}

gradlePlugin {
    plugins {
        create("versioning") {
            id = "im.angry.openeuicc.build.versioning"
            implementationClass = "im.angry.openeuicc.build.VersioningPlugin"
        }
        create("signing") {
            id = "im.angry.openeuicc.build.signing"
            implementationClass = "im.angry.openeuicc.build.SigningPlugin"
        }
        create("tokenizedVersion") {
            id = "im.angry.openeuicc.build.tokenized-version"
            implementationClass = "im.angry.openeuicc.build.TokenizedVersionPlugin"
        }
        create("magiskModule") {
            id = "im.angry.openeuicc.build.magisk-module"
            implementationClass = "im.angry.openeuicc.build.MagiskModulePlugin"
        }
    }
}
