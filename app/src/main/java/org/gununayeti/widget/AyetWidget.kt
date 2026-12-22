package org.gununayeti.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.ZoneId

class AyetWidget : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            GECE_YARISI, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> hepsiniCiz(context)
            else -> super.onReceive(context, intent)
        }
    }

    override fun onUpdate(context: Context, yonetici: AppWidgetManager, idler: IntArray) {
        idler.forEach { ciz(context, yonetici, it) }
        geceYarisiniKur(context)
    }

    override fun onAppWidgetOptionsChanged(context: Context, yonetici: AppWidgetManager, id: Int, secenekler: Bundle) =
        ciz(context, yonetici, id)

    override fun onDisabled(context: Context) =
        context.getSystemService(AlarmManager::class.java).cancel(geceNiyeti(context))

    private fun ciz(context: Context, yonetici: AppWidgetManager, id: Int) {
        val ayet = Ayetler.gununki(context)
        val yukseklik = yonetici.getAppWidgetOptions(id)
            .getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0)
        val gorunum = RemoteViews(context.packageName, duzen(context)).apply {
            setTextViewText(R.id.arapca, ayet.arapca)
            setTextViewText(R.id.meal, ayet.meal)
            setTextViewText(R.id.kunye, ayet.kunye)
            // Kısa widget'ta iki metin sıkışıp okunmaz olur; yalnız meali göster.
            setViewVisibility(R.id.arapca, if (yukseklik in 1 until ARAPCA_ICIN_DP) View.GONE else View.VISIBLE)
            setOnClickPendingIntent(
                R.id.kok,
                PendingIntent.getActivity(
                    context, 0,
                    Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
                ),
            )
        }
        yonetici.updateAppWidget(id, gorunum)
    }

    /**
     * Tam zamanlı alarm izni istememek için esnek alarm: ayet gece yarısından biraz sonra değişebilir.
     * Alarm yeniden başlatmada silinir; sistem açılışta onUpdate çağırdığı için yeniden kurulur.
     */
    private fun geceYarisiniKur(context: Context) {
        val an = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        context.getSystemService(AlarmManager::class.java).set(AlarmManager.RTC, an, geceNiyeti(context))
    }

    private fun geceNiyeti(context: Context) = PendingIntent.getBroadcast(
        context, 0, Intent(context, AyetWidget::class.java).setAction(GECE_YARISI),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    /** Ayrı düzenler: seçim değişince ana ekran görünümü baştan kurar, eski renkler kalmaz. */
    private fun duzen(context: Context) = when (Ayarlar(context).gorunum) {
        Gorunum.SISTEM -> R.layout.widget
        Gorunum.ACIK -> R.layout.widget_acik
        Gorunum.KOYU -> R.layout.widget_koyu
    }

    companion object {
        fun hepsiniCiz(context: Context) {
            val yonetici = AppWidgetManager.getInstance(context)
            val idler = yonetici.getAppWidgetIds(ComponentName(context, AyetWidget::class.java))
            if (idler.isNotEmpty()) AyetWidget().onUpdate(context, yonetici, idler)
        }

        private const val GECE_YARISI = "org.gununayeti.widget.GECE_YARISI"
        private const val ARAPCA_ICIN_DP = 150
    }
}
