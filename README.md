# Günün Ayeti

**[Türkçe](#türkçe) · [English](#english)**

<p>
  <img src="ekran-goruntuleri/widget-koyu.png" width="200" alt="Koyu widget / Dark widget">
  <img src="ekran-goruntuleri/widget-acik.png" width="200" alt="Açık widget / Light widget">
  <img src="ekran-goruntuleri/uygulama.png" width="200" alt="Uygulama / App">
  <img src="ekran-goruntuleri/ayarlar.png" width="200" alt="Ayarlar / Settings">
</p>

## Türkçe

Android ana ekranı için Kur'an-ı Kerim widget'ı. Her gün kısa bir ayeti Arapçası, meali ve sure/ayet numarasıyla gösterir.

**Tamamen çevrimdışı ve reklamsızdır. Kâr amacı gütmez:** ücretsizdir, uygulama içi satın alma yoktur.

> **Bu proje [Claude](https://claude.com/claude-code) (Anthropic'in yapay zekâsı) ile yapıldı.** Kodu Claude yazdı, gösterilecek ayetlerin numaralarını Claude seçti. Ayet ve meal metinleri yapay zekâ tarafından **yazılmadı**: aşağıdaki kaynaklardan değiştirilmeden kopyalandı.

### Özellikler

- Her gün bir ayet; en fazla 1-2 cümlelik, kısa ayetler
- Boyutlandırılabilir ana ekran widget'ı
- Koyu mod: açık, koyu ya da telefonun ayarına uyan görünüm
- Her sabah 09.00'da günde bir bildirim; ayarlardan kapatılabilir. Telefon uykudaysa biraz gecikebilir.
- Önceki günlerin ayetlerine bakma ve paylaşma
- Tamamen çevrimdışı: internet izni yoktur, bu yüzden hiçbir veri gönderemez
- Reklam ve takip yoktur

İstediği iki izin var: bildirim göstermek ve telefon yeniden başlayınca sabah bildirimini tekrar kurmak.

Android 8.0 ve üstü gerekir. APK'yı [Releases](https://github.com/sshcsbb/gunun-ayeti/releases) sayfasından indirebilirsiniz; uygulama mağazalarda henüz yok. Sürüm 0.2.0, sanal telefonda (Android 16) denendi.

### Çeviri (meal) nereden alındı?

**Meal, Elmalılı Muhammed Hamdi Yazır'ındır** (1878-1942): *Hak Dini Kur'an Dili*, ilk baskı 1935-1939.

- Metin, [kuranmeali.com](https://www.kuranmeali.com) sitesindeki "Elmalılı Meali (Orijinal)" bölümünden alındı.
- Piyasadaki sadeleştirmeler değil, Elmalılı'nın kendi cümleleridir. Dili ve yazımı bu yüzden eskidir ("Rabbına", "iyman"); bunlar yazım hatası değildir.
- Her ayet, Türkiye Yazma Eserler Kurumu'nun tenkitli neşriyle harf harf karşılaştırıldı (eski/yeni imlâ farkları ve noktalama dışında). Tutmayan ayetler düzeltilmedi, listeye alınmadı.
- Yazarın vefatının üzerinden 70 yıldan fazla geçmiştir.

**Arapça metin** [Tanzil Project](https://tanzil.net)'in Uthmani metnidir (CC BY 3.0, değiştirilemez).

Bir metinde hata görürseniz lütfen "Issues" bölümünden bildirin.

### Hangi ayetler var?

Toplam **70 ayet**. Liste bitince başa döner.

| No | Sure | Ayetler |
|---:|---|---|
| 2 | Bakara | 45, 152 |
| 3 | Âl-i İmrân | 31 |
| 4 | Nisâ | 28, 40, 106, 110 |
| 6 | En'âm | 103, 162 |
| 7 | A'râf | 55, 204 |
| 9 | Tevbe | 119 |
| 10 | Yûnus | 62 |
| 11 | Hûd | 115 |
| 13 | Ra'd | 28 |
| 15 | Hicr | 9, 49, 98 |
| 16 | Nahl | 128 |
| 17 | İsrâ | 36, 37, 81, 82 |
| 18 | Kehf | 46 |
| 19 | Meryem | 96 |
| 20 | Tâhâ | 14, 46 |
| 21 | Enbiyâ | 107 |
| 22 | Hac | 77 |
| 24 | Nûr | 52 |
| 25 | Furkân | 63 |
| 26 | Şuarâ | 80 |
| 29 | Ankebût | 5, 57, 69 |
| 31 | Lokmân | 17, 18 |
| 33 | Ahzâb | 3, 41, 70 |
| 41 | Fussilet | 46 |
| 42 | Şûrâ | 43 |
| 45 | Câsiye | 15 |
| 49 | Hucurât | 10 |
| 51 | Zâriyât | 19, 56 |
| 53 | Necm | 39 |
| 54 | Kamer | 17 |
| 55 | Rahmân | 60 |
| 62 | Cuma | 10 |
| 64 | Tegâbün | 11 |
| 68 | Kalem | 4 |
| 71 | Nûh | 10 |
| 76 | İnsân | 8 |
| 90 | Beled | 4 |
| 93 | Duhâ | 3, 4, 5, 9, 10, 11 |
| 94 | İnşirâh | 5, 6, 7, 8 |
| 95 | Tîn | 4 |
| 96 | Alak | 5 |
| 99 | Zilzâl | 7 |
| 108 | Kevser | 2 |
| 110 | Nasr | 3 |

### Derleme

JDK 21 ve Android SDK (platform 36) gerekir.

```sh
export ANDROID_HOME=/android/sdk/yolu
./gradlew assembleDebug
```

APK `app/build/outputs/apk/debug/` klasöründe oluşur.

### Ayet ekleme

1. `araclar/ayet_uret.py` içindeki `SECILI` listesine `sure:ayet` biçiminde numara ekleyin. Ayet, doğrulanmış meal dosyasında (`araclar/kaynak/elmalili-asil.txt`) bulunmalıdır.
2. `python3 araclar/ayet_uret.py` çalıştırın.

Metinler elle yazılmaz; betik kaynak dosyalardan aynen kopyalar. 2 cümleden veya 140 harften uzun mealler kesilmez, listeye alınmaz.

### Lisans

Kod [GPL-3.0](LICENSE) (ya da sonraki sürümü) ile lisanslıdır: kullanabilir, değiştirebilir ve dağıtabilirsiniz; değiştirip dağıtırsanız kaynak kodunu aynı lisansla açmanız gerekir. Bu lisans metinleri kapsamaz: Arapça metin Tanzil Project'in koşullarına (CC BY 3.0) tabidir, meal Elmalılı Muhammed Hamdi Yazır'ındır.

---

## English

**Günün Ayeti** ("Verse of the Day") is a Quran widget for the Android home screen. Each day it shows one short verse in Arabic, with its Turkish translation and its surah and verse number. The app's interface and translation are in Turkish.

**It is fully offline and ad-free. It is a non-profit project:** free of charge, with no in-app purchases.

> **This project was made with [Claude](https://claude.com/claude-code), Anthropic's AI.** Claude wrote the code and chose which verse numbers to show. The verses and their translation were **not** written by AI: they were copied unchanged from the sources below.

### Features

- One verse a day, kept short: one or two sentences at most
- Resizable home screen widget
- Dark mode: light, dark, or follow the phone's setting
- One notification a day at 9:00 AM, which you can turn off in the settings. It may arrive a little late if the phone is asleep.
- Browse and share the verses of previous days
- Fully offline: the app has no internet permission, so it cannot send any data
- No ads and no tracking

It asks for two permissions: to show notifications, and to set the morning notification again after the phone restarts.

Requires Android 8.0 or later. You can download the APK from the [Releases](https://github.com/sshcsbb/gunun-ayeti/releases) page; the app is not in any app store yet. Version 0.2.0 has been tested on an emulator (Android 16).

### Sources

- **Arabic text:** the Uthmani text of the [Tanzil Project](https://tanzil.net) (CC BY 3.0, may not be changed).
- **Turkish translation:** Elmalılı Muhammed Hamdi Yazır (1878-1942), *Hak Dini Kur'an Dili*, first printed 1935-1939. The text comes from the "Elmalılı Meali (Orijinal)" entries on [kuranmeali.com](https://www.kuranmeali.com). It is his original wording, not a modern simplified edition, so its language and spelling are old-fashioned.
- **Checking:** every verse was compared letter by letter with the critical edition published by the Manuscripts Institution of Turkey (Türkiye Yazma Eserler Kurumu), apart from punctuation and differences between old and new spelling. Verses that did not match were left out, not corrected.

The app contains **70 verses**, listed by surah and verse number in the [table above](#hangi-ayetler-var). If you find a mistake in a text, please open an issue.

### Building

You need JDK 21 and the Android SDK (platform 36).

```sh
export ANDROID_HOME=/path/to/android/sdk
./gradlew assembleDebug
```

The APK is created in `app/build/outputs/apk/debug/`.

### License

The code is licensed under [GPL-3.0](LICENSE) or later: you may use, change and share it, but if you distribute a changed version you must release its source code under the same license. This license does not cover the texts: the Arabic text is under the Tanzil Project's terms (CC BY 3.0), and the translation is by Elmalılı Muhammed Hamdi Yazır.
