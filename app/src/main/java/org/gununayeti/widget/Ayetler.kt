package org.gununayeti.widget

import android.content.Context
import java.time.LocalDate

data class Ayet(val sure: String, val sureNo: Int, val ayetNo: Int, val arapca: String, val meal: String) {
    val kunye get() = "$sure, $sureNo:$ayetNo"
}

/** assets/ayetler.txt içindeki ayetler. Dosyayı araclar/ayet_uret.py üretir. */
object Ayetler {
    @Volatile private var onbellek: List<Ayet>? = null

    fun hepsi(context: Context): List<Ayet> = onbellek ?: context.assets.open("ayetler.txt")
        .bufferedReader().useLines { satirlar ->
            satirlar.filter { it.isNotBlank() && !it.startsWith("#") }.map {
                val p = it.split("|")
                Ayet(p[0], p[1].toInt(), p[2].toInt(), p[3], p[4])
            }.toList()
        }.also { onbellek = it }

    /** Aynı gün herkes aynı ayeti görür; liste bitince başa döner. */
    fun gununki(context: Context, gun: LocalDate = LocalDate.now()): Ayet {
        val liste = hepsi(context)
        return liste[Math.floorMod(gun.toEpochDay(), liste.size.toLong()).toInt()]
    }
}
