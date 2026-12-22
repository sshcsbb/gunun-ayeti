package org.gununayeti.widget

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.RadioGroup
import android.widget.Switch

class AyarlarActivity : TemaliActivity() {
    private lateinit var bildirim: Switch

    override fun onCreate(durum: Bundle?) {
        super.onCreate(durum)
        setContentView(R.layout.activity_ayarlar)
        findViewById<android.view.View>(R.id.kok).sistemCubuguBoslugu()

        val secenekler = mapOf(
            R.id.gorunum_sistem to Gorunum.SISTEM, R.id.gorunum_acik to Gorunum.ACIK, R.id.gorunum_koyu to Gorunum.KOYU,
        )
        findViewById<RadioGroup>(R.id.gorunum).apply {
            check(secenekler.entries.first { it.value == Ayarlar(context).gorunum }.key)
            setOnCheckedChangeListener { _, id ->
                val yeni = secenekler[id] ?: return@setOnCheckedChangeListener
                if (yeni == Ayarlar(context).gorunum) return@setOnCheckedChangeListener
                Ayarlar(context).gorunum = yeni
                AyetWidget.hepsiniCiz(context)
                recreate()
            }
        }

        bildirim = findViewById(R.id.bildirim)
        bildirim.setOnClickListener { if (bildirim.isChecked) bildirimiAc() else Bildirim.kapat(this) }
        findViewById<android.view.View>(R.id.geri).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        bildirim.isChecked = Bildirim.acikMi(this)
    }

    private fun bildirimiAc() {
        Bildirim.ac(this)
        if (Bildirim.acikMi(this)) return
        val sorulabilir = Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (sorulabilir) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1) else sistemAyari()
    }

    override fun onRequestPermissionsResult(kod: Int, izinler: Array<out String>, sonuc: IntArray) {
        bildirim.isChecked = Bildirim.acikMi(this)
        // Daha önce reddedildiyse Android soru göstermez; kullanıcıyı sistem ayarına götür.
        if (Build.VERSION.SDK_INT >= 33 && sonuc.firstOrNull() == PackageManager.PERMISSION_DENIED &&
            !shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)
        ) sistemAyari()
    }

    private fun sistemAyari() = startActivity(
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName),
    )
}
