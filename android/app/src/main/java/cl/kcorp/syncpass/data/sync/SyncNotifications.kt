package cl.kcorp.syncpass.data.sync

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import cl.kcorp.syncpass.MainActivity

/**
 * Notificaciones locales de la cola de sincronización.
 *
 * No son push: se generan en el dispositivo cuando WorkManager termina un
 * intento o quedan registros pendientes. En Android 13+ requieren el permiso
 * POST_NOTIFICATIONS; si no está concedido, simplemente no se publican.
 */
object SyncNotifications {

    const val CHANNEL_ID = "syncpass_sync"
    private const val ID_PENDING = 4101
    private const val ID_RESULT = 4102

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Sincronización",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Estado de la cola offline de SyncPass"
        }
        manager.createNotificationChannel(channel)
    }

    fun notifyPending(context: Context, pendientes: Int) {
        if (pendientes <= 0) return
        post(
            context = context,
            id = ID_PENDING,
            titulo = "Sincronización pendiente",
            texto = "$pendientes registro(s) esperando conexión o reintento.",
        )
    }

    fun notifySynced(context: Context, sincronizados: Int) {
        if (sincronizados <= 0) return
        post(
            context = context,
            id = ID_RESULT,
            titulo = "Sincronización completada",
            texto = "$sincronizados registro(s) enviado(s) al servidor.",
        )
    }

    fun notifyError(context: Context) {
        post(
            context = context,
            id = ID_RESULT,
            titulo = "No se pudo sincronizar",
            texto = "Revisa la conexión. Los registros siguen guardados en el dispositivo.",
        )
    }

    private fun post(context: Context, id: Int, titulo: String, texto: String) {
        if (!puedeNotificar(context)) return
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(id, notification)
        }
    }

    private fun puedeNotificar(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val concedido = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!concedido) return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
}
