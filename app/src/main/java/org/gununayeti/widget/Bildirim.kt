package org.gununayeti.widget

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/** Her sabah 09.00'da günün ayetini bildirir. */
object Bildirim {
    private const val KANAL = "gunun_ayeti"
    const val VAKIT = "org.gununayeti.widget.BILDIRIM_VAKTI"
    private val SAAT = LocalTime.of(9, 0)
    /** Telefon 09.00'da kapalıysa bildirim öğlene kadar açılışta gelir; sonrası ertesi güne kalır. */
    private val EN_GEC = LocalTime.NOON

    fun acikMi(context: Context) =
        Ayarlar(context).bildirim && context.getSystemService(NotificationManager::class.java).areNotificationsEnabled()

    /** Kullanıcı bildirimi açtığında: saat geçmişse ilk bildirim yarın gelsin. */
    fun ac(context: Context) {
        val simdi = LocalDateTime.now()
        Ayarlar(context).run {
            bildirim = true
            if (simdi.toLocalTime() >= SAAT) sonBildirim = simdi.toLocalDate()
        }
        kur(context)
    }

    fun kapat(context: Context) {
        Ayarlar(context).bildirim = false
        kur(context)
    }

    /**
     * Tam zamanlı alarm özel izin istediği için iki esnek alarm kurulur: ilki 09.00-09.10 arasında,
     * ikincisi telefon derin uykudaysa çalar. Hangisi önce gelirse o gönderir, diğeri boş geçer.
     */
    fun kur(context: Context) {
        val alarm = context.getSystemService(AlarmManager::class.java)
        val ayarlar = Ayarlar(context)
        if (!ayarlar.bildirim) {
            alarm.cancel(niyet(context, 0))
            alarm.cancel(niyet(context, 1))
            return
        }
        val simdi = LocalDateTime.now()
        val bugunBitti = ayarlar.sonBildirim == simdi.toLocalDate() || simdi.toLocalTime() >= EN_GEC
        val gun = simdi.toLocalDate().plusDays(if (bugunBitti) 1 else 0)
        val an = gun.atTime(SAAT).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        alarm.setWindow(AlarmManager.RTC_WAKEUP, an, 10 * 60_000L, niyet(context, 0))
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, an, niyet(context, 1))
    }

    fun gonder(context: Context) {
        val ayarlar = Ayarlar(context)
        val simdi = LocalDateTime.now()
        if (!acikMi(context) || ayarlar.sonBildirim == simdi.toLocalDate() || simdi.toLocalTime() < SAAT) return
        ayarlar.sonBildirim = simdi.toLocalDate()

        val yonetici = context.getSystemService(NotificationManager::class.java)
        yonetici.createNotificationChannel(
            NotificationChannel(KANAL, context.getString(R.string.kanal), NotificationManager.IMPORTANCE_DEFAULT),
        )
        val ayet = Ayetler.gununki(context)
        val ac = PendingIntent.getActivity(
            context, 1,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        yonetici.notify(
            1,
            Notification.Builder(context, KANAL)
                .setSmallIcon(R.drawable.ic_bildirim)
                .setColor(context.getColor(R.color.ikon_zemin))
                .setContentTitle(ayet.kunye)
                .setContentText(ayet.meal)
                .setStyle(Notification.BigTextStyle().bigText("${ayet.arapca}\n\n${ayet.meal}"))
                .setContentIntent(ac)
                .setAutoCancel(true)
                .build(),
        )
    }

    private fun niyet(context: Context, no: Int) = PendingIntent.getBroadcast(
        context, no, Intent(context, BildirimAlici::class.java).setAction(VAKIT),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
}

/** Alarm çalınca bildirir; açılış, güncelleme ve saat değişiminde alarmı yeniden kurar. */
class BildirimAlici : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Bildirim.VAKIT) Bildirim.gonder(context)
        Bildirim.kur(context)
    }
}
