package com.carlight.launcher.car

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import com.carlight.launcher.R
import com.carlight.launcher.ui.SettingsActivity

internal object BeltNotification {
    private const val CHANNEL = "maintenance"
    private const val ID = 410
    private const val KEY = "belt_notification"

    fun update(ctx: Context, prefs: SharedPreferences, belt: CarData.Item, odo: Int) {
        val status = belt.status(odo)
        val due = belt.lastKm + belt.everyKm
        // Una alerta por etapa y cambio, incluso si el usuario descarta la anterior.
        val key = if (status == 0) null else "${belt.lastKm}:$due:$status"
        if (prefs.getString(KEY, null) == key) return
        val manager = ctx.getSystemService(NotificationManager::class.java)
        if (key == null) {
            manager.cancel(ID)
        } else {
            manager.createNotificationChannel(NotificationChannel(CHANNEL,
                ctx.getString(R.string.cat_maintenance), NotificationManager.IMPORTANCE_DEFAULT))
            val intent = Intent(ctx, SettingsActivity::class.java).putExtra(SettingsActivity.EXTRA_CAR, true)
            val open = PendingIntent.getActivity(ctx, ID, intent, PendingIntent.FLAG_IMMUTABLE)
            val message = if (status == 2) R.string.belt_due else R.string.car_change_next
            val notification = Notification.Builder(ctx, CHANNEL)
                .setSmallIcon(R.drawable.ic_wrench)
                .setContentTitle(belt.name)
                .setContentText(ctx.getString(message, "%,d km".format(due).replace(',', '.')))
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
            manager.notify(ID, notification)
        }
        prefs.edit().putString(KEY, key).apply()
    }
}
