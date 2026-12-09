package pt.ipleiria.gymrank

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import pt.ipleiria.gymrank.ui.GymRankApp
import pt.ipleiria.gymrank.ui.GymRankTheme
import pt.ipleiria.gymrank.ui.Textos

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            navigationBarStyle = androidx.activity.SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            statusBarStyle = androidx.activity.SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        Textos.ingles = getSharedPreferences("gymrank", MODE_PRIVATE).getBoolean("ingles", false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7)
        }
        Estado.abrirTreino = intent?.action == TreinoService.ACTION_ABRIR_TREINO
        setContent {
            GymRankTheme {
                GymRankApp()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == TreinoService.ACTION_ABRIR_TREINO) Estado.abrirTreino = true
    }
}

object Estado {
    var abrirTreino: Boolean = false
}

