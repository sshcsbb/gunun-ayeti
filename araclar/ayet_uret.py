#!/usr/bin/env python3
"""Seçili ayetleri kaynak metinlerden alıp app/src/main/assets/ayetler.txt üretir.

Ayet eklemek için SECILI listesine "sure:ayet" yaz, sonra çalıştır:
    python3 araclar/ayet_uret.py
Metinler elle yazılmaz; harfi harfine kaynak dosyalardan kopyalanır.
Meal dosyasında yalnız doğrulanmış ayetler vardır; orada olmayan ayet eklenemez.
"""
import random
import re
from pathlib import Path

KOK = Path(__file__).resolve().parent
ARAPCA = KOK / "kaynak/uthmani.txt"
MEAL = KOK / "kaynak/elmalili-asil.txt"
CIKTI = KOK.parent / "app/src/main/assets/ayetler.txt"

SECILI = """
2:45 2:152 3:31 4:28 4:40 4:106 4:110 6:103 6:162 7:55 7:204 9:119 10:62 11:115 13:28 15:9 15:49 15:98
16:128 17:36 17:37 17:81 17:82 18:46 19:96 20:14 20:46 21:107 22:77 24:52 25:63 26:80 29:5 29:57 29:69
31:17 31:18 33:3 33:41 33:70 41:46 42:43 45:15 49:10 51:19 51:56 53:39 54:17 55:60 62:10 64:11 68:4 71:10 76:8
90:4 93:3 93:4 93:5 93:9 93:10 93:11 94:5 94:6 94:7 94:8 95:4 96:5 99:7 108:2 110:3
""".split()

SURELER = """Fâtiha,Bakara,Âl-i İmrân,Nisâ,Mâide,En'âm,A'râf,Enfâl,Tevbe,Yûnus,Hûd,Yûsuf,Ra'd,İbrâhîm,Hicr,Nahl,İsrâ,Kehf,Meryem,Tâhâ,Enbiyâ,Hac,Mü'minûn,Nûr,Furkân,Şuarâ,Neml,Kasas,Ankebût,Rûm,Lokmân,Secde,Ahzâb,Sebe',Fâtır,Yâsîn,Sâffât,Sâd,Zümer,Mü'min,Fussilet,Şûrâ,Zuhruf,Duhân,Câsiye,Ahkâf,Muhammed,Fetih,Hucurât,Kâf,Zâriyât,Tûr,Necm,Kamer,Rahmân,Vâkıa,Hadîd,Mücâdele,Haşr,Mümtehine,Saf,Cuma,Münâfikûn,Tegâbün,Talâk,Tahrîm,Mülk,Kalem,Hâkka,Meâric,Nûh,Cin,Müzzemmil,Müddessir,Kıyâmet,İnsân,Mürselât,Nebe',Nâziât,Abese,Tekvîr,İnfitâr,Mutaffifîn,İnşikâk,Bürûc,Târık,A'lâ,Gâşiye,Fecr,Beled,Şems,Leyl,Duhâ,İnşirâh,Tîn,Alak,Kadir,Beyyine,Zilzâl,Âdiyât,Kâria,Tekâsür,Asr,Hümeze,Fîl,Kureyş,Mâûn,Kevser,Kâfirûn,Nasr,Tebbet,İhlâs,Felak,Nâs""".split(",")


# Widget'ta tek bakışta okunsun: en çok 2 cümle. Ayet asla kesilmez; uzunsa hiç alınmaz.
EN_COK_HARF = 140
EN_COK_CUMLE = 2


def kisa_mi(metin):
    cumle = len(re.findall(r'[.!?]+(?=\s|"|$)', metin))
    return len(metin) <= EN_COK_HARF and cumle <= EN_COK_CUMLE


def oku(yol):
    ayetler, notlar = {}, []
    for satir in yol.read_text(encoding="utf-8-sig").splitlines():
        if satir.startswith("#"):
            notlar.append(satir)
        elif satir.strip():
            s, a, metin = satir.split("|", 2)
            ayetler[int(s), int(a)] = metin.strip()
    return ayetler, notlar


def main():
    assert len(SURELER) == 114
    assert len(set(SECILI)) == len(SECILI), "yinelenen ayet var"
    arapca, not_a = oku(ARAPCA)
    meal, not_m = oku(MEAL)
    assert len(arapca) == 6236
    eksik = [r for r in SECILI if tuple(map(int, r.split(":"))) not in meal]
    assert not eksik, f"meal dosyasında yok: {eksik}"
    satirlar, atlanan, uzun = [], [], []
    for ref in SECILI:
        k = s, a = tuple(map(int, ref.split(":")))
        # Bazı mealler ardışık ayetleri tek cümlede birleştirir; o zaman
        # tek ayetin altında başka ayetlerin meali de görünür. Bunları alma.
        if meal[k] in (meal.get((s, a - 1)), meal.get((s, a + 1))):
            atlanan.append(ref)
            continue
        if not kisa_mi(meal[k]):
            uzun.append(ref)
            continue
        assert "|" not in arapca[k] + meal[k]
        satirlar.append(f"{SURELER[s-1]}|{s}|{a}|{arapca[k]}|{meal[k]}")
    # Aynı surenin ayetleri art arda günlere düşmesin; sabit tohum, hep aynı sıra.
    random.Random(114).shuffle(satirlar)
    CIKTI.write_text("\n".join(not_a + not_m + satirlar) + "\n", encoding="utf-8")
    print(f"{len(satirlar)} ayet yazıldı; uzun olduğu için atlanan: {' '.join(uzun) or '-'}; birleşik meal nedeniyle atlanan: {' '.join(atlanan) or '-'}")


if __name__ == "__main__":
    main()
