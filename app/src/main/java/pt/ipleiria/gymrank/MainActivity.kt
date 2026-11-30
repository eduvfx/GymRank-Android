package pt.ipleiria.gymrank

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import pt.ipleiria.gymrank.ui.GymRankApp
import pt.ipleiria.gymrank.ui.GymRankTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GymRankTheme {
                GymRankApp()
            }
        }
    }
}
