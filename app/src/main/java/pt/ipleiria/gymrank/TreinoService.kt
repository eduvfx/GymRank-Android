package pt.ipleiria.gymrank

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import pt.ipleiria.gymrank.data.Sessoes

class TreinoService : Service() {

    private val escopo = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var activo = true
    private var descansoAnterior = 0
    private var ciclo: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        criarCanal()
        val inicial = notificacao("Treino em curso")
        inicial.flags = inicial.flags or Notification.FLAG_NO_CLEAR or Notification.FLAG_ONGOING_EVENT
        startForeground(ID, inicial)
        ciclo?.cancel()
        ciclo = escopo.launch {
            while (true) {
                val sessao = Sessoes(this@TreinoService).actual()
                if (sessao == null || !activo) {
                    parar()
                    return@launch
                }
                val descanso = sessao.descansoRestante()
                val texto = if (descanso > 0) {
                    "Descanso: %02d:%02d".format(descanso / 60, descanso % 60)
                } else {
                    "Treino em curso · %02d:%02d".format(sessao.decorrido() / 60, sessao.decorrido() % 60)
                }
                (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                    .notify(ID, notificacao(texto))
                if (descanso == 0 && descansoAnterior > 0) tocarSom()
                descansoAnterior = descanso
                delay(1000)
            }
        }
        return START_STICKY
    }

    private fun notificacao(texto: String): Notification {
        val abrir = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                action = ACTION_ABRIR_TREINO
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val construtor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CANAL)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return construtor
            .setContentTitle("GymRank")
            .setContentText(texto)
            .setSmallIcon(R.drawable.ic_stat_treino)
            .setLargeIcon(android.graphics.BitmapFactory.decodeResource(resources, R.drawable.icone_frente))
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setCategory(Notification.CATEGORY_STOPWATCH)
            .setOngoing(true)
            .setAutoCancel(false)
            .setOnlyAlertOnce(true)
            .setContentIntent(abrir)
            .build()
            .also { it.flags = it.flags or Notification.FLAG_NO_CLEAR or Notification.FLAG_ONGOING_EVENT }
    }

    private fun tocarSom() {
        try {
            android.media.ToneGenerator(android.media.AudioManager.STREAM_NOTIFICATION, 70)
                .startTone(android.media.ToneGenerator.TONE_PROP_BEEP2, 400)
        } catch (erro: Exception) {
        }
    }

    private fun criarCanal() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(CANAL, "Treino em curso", NotificationManager.IMPORTANCE_LOW)
            canal.setShowBadge(false)
            (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(canal)
        }
    }

    private fun parar() {
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        ciclo?.cancel()
        activo = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(ID)
        super.onDestroy()
    }

    companion object {
        const val CANAL = "treino_em_curso"
        const val ID = 21
        const val ACTION_ABRIR_TREINO = "pt.ipleiria.gymrank.ABRIR_TREINO"

        fun arrancar(contexto: Context) {
            val intent = Intent(contexto, TreinoService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                contexto.startForegroundService(intent)
            } else {
                contexto.startService(intent)
            }
        }

        fun parar(contexto: Context) {
            (contexto.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(ID)
            contexto.stopService(Intent(contexto, TreinoService::class.java))
        }
    }
}
