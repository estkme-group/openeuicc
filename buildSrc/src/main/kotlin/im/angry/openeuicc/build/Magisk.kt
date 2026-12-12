package im.angry.openeuicc.build

import com.android.build.api.artifact.Artifacts
import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.gradle.api.DefaultTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.*
import org.gradle.api.provider.*
import org.gradle.api.tasks.*
import org.gradle.api.tasks.bundling.*
import java.io.Serializable
import javax.inject.Inject
import kotlin.text.replace

interface MagiskModuleExtension {
    val supportUrl: Property<String>
}

class MagiskModulePlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val applicationExt = project.extensions.getByType(ApplicationExtension::class.java)
        val androidComponents = project.extensions.getByType(ApplicationAndroidComponentsExtension::class.java)
        val extension = project.extensions.create("magiskModule", MagiskModuleExtension::class.java)
        // Magisk Module are generated only for debug builds
        // Release builds are intended for AOSP integration
        androidComponents.onVariants(androidComponents.selector().withBuildType("debug")) { variant ->
            val assembleName = "assemble${variant.name.replaceFirstChar { it.uppercase() }}"
            val taskName = "${assembleName}MagiskModule"
            val dirName = "${taskName}Dir"
            val output = variant.outputs.first { it.versionName.isPresent && it.versionCode.isPresent }
            val moduleConfiguration = mapOf(
                "{APP_NAME}" to project.rootProject.name,
                "{PKG_NAME}" to checkNotNull(applicationExt.defaultConfig.applicationId),
                "{BUILD_TYPE}" to checkNotNull(variant.buildType),
                "{VERSION_NAME}" to output.versionName.get(),
                "{VERSION_CODE}" to output.versionCode.get().toString(),
                "{SUPPORT_URL}" to extension.supportUrl.get(),
            )
            val moduleDirTask = project.tasks.register(dirName, MagiskModuleDirTask::class.java) {
                description = "Create Magisk module directory for ${variant.name} variant"
                dependsOn(assembleName)
                configuration.set(moduleConfiguration)
                artifacts = project.provider { variant.artifacts }
                with(project.layout) {
                    outputDir.set(buildDirectory.dir("magisk/${variant.name}"))
                    magiskDir.set(projectDirectory.dir("magisk"))
                }
                with(project.rootProject.layout) {
                    whitelistFile.set(projectDirectory.file("privapp_whitelist_im.angry.openeuicc.xml"))
                }
            }
            project.tasks.register(taskName, Zip::class.java) {
                description = "Create Magisk module for ${variant.name} variant"
                dependsOn(moduleDirTask)
                from(moduleDirTask.flatMap { it.outputDir })
                archiveFileName.set("magisk-${variant.name}.zip")
                destinationDirectory.set(project.layout.buildDirectory.dir("magisk"))
                entryCompression = ZipEntryCompression.DEFLATED
            }
        }
    }
}

private abstract class MagiskModuleDirTask : DefaultTask() {
    companion object {
        private val META_FILES = arrayOf("update-binary", "updater-script")
    }

    @get:Inject
    abstract val fs: FileSystemOperations

    @get:Input
    abstract val configuration: MapProperty<String, String>

    @get:InputFile
    abstract val whitelistFile: RegularFileProperty

    @get:InputDirectory
    abstract val magiskDir: DirectoryProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @get:Internal
    abstract var artifacts: Provider<Artifacts>

    @TaskAction
    fun build() {
        val config = configuration.get()
        val rootDir = outputDir.get().asFile
        val permPath = rootDir.resolve(formatText("system/system_ext/etc/permissions/privapp_whitelist_{PKG_NAME}.xml"))
        val appPath = rootDir.resolve(formatText("system/system_ext/priv-app/{APP_NAME}/{APP_NAME}.apk"))
        val metaDir = rootDir.resolve("META-INF/com/google/android")

        fs.delete {
            delete(rootDir)
        }
        fs.copy {
            val loader = artifacts.map { it.getBuiltArtifactsLoader() }.get()
            val folder = artifacts.flatMap { it.get(SingleArtifact.APK) }.get()
            val artifacts = checkNotNull(loader.load(folder)) { "Cannot load artifacts from $folder" }
            from(artifacts.elements.first().outputFile) { rename { appPath.name } }
            into(appPath.parentFile)
        }
        fs.copy {
            from(whitelistFile)
            into(permPath.parentFile)
        }
        fs.copy {
            from(magiskDir) { include(*META_FILES) }
            into(metaDir)
        }
        magiskDir.asFileTree.filterNot { it.name in META_FILES }
            .forEach { rootDir.resolve(it.name).writeText(formatText(it.readText())) }
    }

    private fun formatText(text: String) = configuration.get().entries
        .fold(text) { text, (placeholder, value) -> text.replace(placeholder, value) }
}
