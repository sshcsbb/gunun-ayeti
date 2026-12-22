package org.gununayeti.widget

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import java.time.LocalDate

/** Kullanıcının seçimleri; yalnız telefonda saklanır. */
class Ayarlar(context: Context) {
    private val kayit = context.getSharedPreferences("ayarlar", Context.MODE_PRIVATE)

    var gorunum: Gorunum
        get() = Gorunum.entries.firstOrNull { it.name == kayit.getString("gorunum", null) } ?: Gorunum.SISTEM
        set(deger) = kayit.edit().putString("gorunum", deger.name).apply()

    var bildirim: Boolean
        get() = kayit.getBoolean("bildirim", true)
        set(deger) = kayit.edit().putBoolean("bildirim", deger).apply()

    /** Android 13+ bildirim izni ilk açılışta bir kez sorulur. */
    var izinSoruldu: Boolean
        get() = kayit.getBoolean("izin_soruldu", false)
        set(deger) = kayit.edit().putBoolean("izin_soruldu", deger).apply()

    /** Günde birden fazla bildirim gitmesin diye son gönderilen gün. */
    var sonBildirim: LocalDate?
        get() = kayit.getString("son_bildirim", null)?.let(LocalDate::parse)
        set(deger) = kayit.edit().putString("son_bildirim", deger?.toString()).apply()
}

enum class Gorunum { SISTEM, ACIK, KOYU }

/** Seçilen görünümü (açık/koyu) uygulayan ekranların ortak atası. */
abstract class TemaliActivity : Activity() {
    private lateinit var kurulan: Gorunum

    override fun attachBaseContext(temel: Context) {
        super.attachBaseContext(temel)
        kurulan = Ayarlar(temel).gorunum
        val gece = when (kurulan) {
            Gorunum.SISTEM -> return
            Gorunum.ACIK -> Configuration.UI_MODE_NIGHT_NO
            Gorunum.KOYU -> Configuration.UI_MODE_NIGHT_YES
        }
        val eski = temel.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()
        applyOverrideConfiguration(Configuration().apply {
            fontScale = 0f // 0: kullanıcının yazı boyutu ayarına dokunma
            uiMode = eski or gece
        })
    }

    override fun onResume() {
        super.onResume()
        if (Ayarlar(this).gorunum != kurulan) recreate()
    }
}
