plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

val caminhoDoProjecto = rootDir.absolutePath
val caminhoTemNaoAscii = caminhoDoProjecto.any { it.code > 127 }

allprojects {
    if (caminhoTemNaoAscii) {
        val pastaSegura = File(System.getProperty("java.io.tmpdir"), "GymRankBuild")
        layout.buildDirectory.set(File(pastaSegura, project.name))
    }
}
