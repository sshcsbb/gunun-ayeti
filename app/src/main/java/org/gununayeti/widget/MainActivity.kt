package org.gununayeti.widget

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.widget.Button
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : TemaliActivity() {
    /** Bugüne göre kaç gün geride olunduğu; ileriki günler gösterilmez. */
    private var geri = 0L

    override fun onCreate(durum: Bundle?) {
        super.onCreate(durum)
        setContentView(R.layout.activity_main)
        geri = durum?.getLong(GERI) ?: 0L

        findViewById<View>(R.id.kok).sistemCubuguBoslugu()

        findViewById<Button>(R.id.onceki).setOnClickListener { geri++; goster() }
        findViewById<Button>(R.id.sonraki).setOnClickListener { geri--; goster() }
        findViewById<Button>(R.id.paylas).setOnClickListener { paylas() }
        findViewById<Button>(R.id.widget_ekle).setOnClickListener { widgetEkle() }
        findViewById<View>(R.id.ayarlar).setOnClickListener { startActivity(Intent(this, AyarlarActivity::class.java)) }
        ilkAcilis()
    }

    override fun onResume() {
        super.onResume()
        goster()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        geri = 0
    }

    override fun onSaveInstanceState(durum: Bundle) {
        super.onSaveInstanceState(durum)
        durum.putLong(GERI, geri)
    }

    /** Bildirim varsayılan olarak açıktır; Android 13+ için izni ilk açılışta bir kez sor. */
    private fun ilkAcilis() {
        val ayarlar = Ayarlar(this)
        if (ayarlar.izinSoruldu) return Bildirim.kur(this)
        ayarlar.izinSoruldu = true
        Bildirim.ac(this)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
    }

    private fun gun() = LocalDate.now().minusDays(geri)

    private fun goster() {
        val ayet = Ayetler.gununki(this, gun())
        findViewById<TextView>(R.id.tarih).text =
            gun().format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale.forLanguageTag("tr")))
        findViewById<TextView>(R.id.arapca).text = ayet.arapca
        findViewById<TextView>(R.id.meal).text = ayet.meal
        findViewById<TextView>(R.id.kunye).text = ayet.kunye
        findViewById<Button>(R.id.sonraki).isEnabled = geri > 0
        findViewById<ScrollView>(R.id.kaydir).scrollTo(0, 0)
    }

    private fun paylas() {
        val a = Ayetler.gununki(this, gun())
        val metin = "${a.arapca}\n\n${a.meal}\n\n(${a.kunye})"
        startActivity(
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, metin), null,
            ),
        )
    }

    private fun widgetEkle() {
        val yonetici = getSystemService(AppWidgetManager::class.java)
        val istendi = yonetici.isRequestPinAppWidgetSupported &&
            yonetici.requestPinAppWidget(ComponentName(this, AyetWidget::class.java), null, null)
        if (!istendi) Toast.makeText(this, R.string.elle_ekle, Toast.LENGTH_LONG).show()
    }

    private companion object { const val GERI = "geri" }
}

/** Android 15+ içeriği sistem çubuklarının altına uzatır; kenar boşluğu bırak. */
internal fun View.sistemCubuguBoslugu() {
    if (Build.VERSION.SDK_INT < 30) return
    setOnApplyWindowInsetsListener { v, i ->
        val b = i.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
        v.setPadding(b.left, b.top, b.right, b.bottom)
        WindowInsets.CONSUMED
    }
}
