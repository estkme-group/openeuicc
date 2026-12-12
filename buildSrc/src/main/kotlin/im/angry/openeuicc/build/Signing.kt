package im.angry.openeuicc.build

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.gradle.kotlin.dsl.configure
import java.util.Properties

interface KeystorePropertiesExtension {
    val storeTypeField: Property<String>
    val storeFileField: Property<String>
    val storePasswordField: Property<String>
    val keyAliasField: Property<String>
    val keyPasswordField: Property<String>
}

class SigningPlugin : Plugin<Project> {
    private val signingName = "default"

    override fun apply(project: Project) {
        val extension = project.extensions.create("keystore", KeystorePropertiesExtension::class.java)

        extension.storeTypeField.convention("storeType")
        extension.storeFileField.convention("storeFile")
        extension.storePasswordField.convention("storePassword")
        extension.keyAliasField.convention("keyAlias")
        extension.keyPasswordField.convention("keyPassword")

        project.configure<ApplicationExtension> {
            val properties = project.keystoreProperties ?: return@configure // Skip if not found

            val apkSigningConfig = signingConfigs.create(signingName) {
                storeType = properties.getProperty(extension.storeTypeField.get()).orEmpty().ifEmpty { "JKS" }
                storeFile = project.file(properties.getProperty(extension.storeFileField.get()))
                storePassword = properties.getProperty(extension.storePasswordField.get())
                keyAlias = properties.getProperty(extension.keyAliasField.get())
                keyPassword = properties.getProperty(extension.keyPasswordField.get())
            }

            buildTypes.configureEach {
                signingConfig = apkSigningConfig
            }
        }
    }
}

private val Project.keystoreProperties: Properties?
    get() = try {
        Properties().apply {
            rootProject.file("keystore.properties").inputStream()
                .use { load(it) }
            val storeFile = checkNotNull(getProperty("storeFile")) {
                "storeFile not found in keystore.properties"
            }
            check(rootProject.file(storeFile).exists()) {
                "Keystore file $storeFile does not exist"
            }
        }
    } catch (_: Exception) {
        null
    }
