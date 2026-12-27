# Aksara Nusantara — APK Aja

Aplikasi Android offline untuk **transliterasi dua arah Latin ⇄ Aksara Nusantara**: **Aksara Jawa, Aksara Bali, Aksara Sunda, Surat Batak (Toba), dan Aksara Lontara (Bugis)**. Tanpa iklan, tanpa pelacakan, tanpa izin apa pun. Dibuat oleh [APK Aja](https://apkaja.com/apk/aksara/).

## Fitur

- **Latin → Aksara** dan **Aksara → Latin** (tombol *Tukar* untuk membalik hasil menjadi masukan).
- Lima aksara: **Jawa** (Hanacaraka), **Bali**, **Sunda**, **Batak** (Toba), **Lontara** (Bugis).
- Konversi langsung saat mengetik; contoh kalimat per aksara satu ketukan.
- **Salin** ke papan klip, **Bagikan**, **Hapus**.
- Angka Latin dikonversi ke angka aksara (Jawa, Bali, Sunda).
- **Offline penuh**, **tanpa izin**, ukuran APK ±261 KB (termasuk 5 font Noto).

## Aturan transliterasi

Mesin `Aksara.java` ditulis murni Java tanpa dependensi Android sehingga bisa diuji di JVM desktop.

| Aksara | Virama / konsonan mati | Tanda khusus | Vokal |
|---|---|---|---|
| Jawa | pangkon (U+A9C0); gugus konsonan memakai pasangan | cecak (ng), layar (r), wignyan (h) | a, i, u, e pepet (ꦼ), é taling (ꦺ), o taling+tarung (ꦺꦴ) |
| Bali | adeg-adeg (U+1B44) / gantungan | cecek (ng), surang (r), bisah (h) | ulu, suku, pepet, taling, taling+tedung |
| Sunda | pamaeh (U+1BAA) | panyecek (ng), panglayar (r), pangwisad (h) | panghulu, panyuku, pamepet (e), panaelaeng (é), paneuleung (eu), panolong (o) |
| Batak (Toba) | pangolat (U+1BF2) | tanda ng, tanda h | e, i, o, u (a melekat) |
| Lontara | **tidak ada virama** — konsonan mati tidak ditulis | — | i, u, e, o, ae; vokal awal memakai huruf a (ᨕ) + tanda vokal |

Catatan penting:

- **Huruf `e`**: pada aksara Jawa dan Bali, `e` di akhir kata ditulis taling (é) dan di tengah kata ditulis pepet (schwa) — heuristik yang lazim dipakai untuk teks Latin Indonesia; gunakan `é`/`ê` jika ingin memaksa.
- **Surat Batak tidak punya huruf ka asli**; bunyi /k/ ditulis dengan *ha* (ᯂ). Akibatnya arah balik Batak→Latin akan membaca /k/ sebagai `h`.
- **Lontara tanpa virama**: arah Latin→Lontara membuang konsonan mati, dan arah baliknya akan menyisipkan `a` (mis. *krama* → *karama*). Ini sifat aksara aslinya, bukan bug.
- Unsur Sanskerta/kata serapan (mis. *dh, th, sy, kh*) pada aksara Jawa/Bali dipetakan ke huruf murda.
- Transliterasi otomatis berbasis aturan Unicode; ejaan di naskah klasik atau ragam daerah tertentu bisa berbeda.

## Unduh

APK resmi hanya dirilis lewat **GitHub Releases** repositori ini:

- [Rilis terbaru](../../releases/latest) — `apkaja-aksara-1.0.0.apk` + `.sha256`
- Halaman informasi & tautan: https://apkaja.com/apk/aksara/

```bash
sha256sum apkaja-aksara-1.0.0.apk
```

## Kompatibilitas

| | |
|---|---|
| Paket | `com.apkaja.aksara` |
| Versi | 1.0.0 (versionCode 1) |
| Android minimal | 7.0 (API 24) |
| Target SDK | 35 (Android 15) |
| Lisensi kode | MIT |
| Izin | tidak ada |
| Ukuran APK | ±261 KB |

## Struktur proyek

```
AndroidManifest.xml
app.json
res/values/strings.xml
res/mipmap-*/ic_launcher.png
assets/fonts/NotoSansJavanese.ttf    font aksara (SIL OFL 1.1)
assets/fonts/NotoSansBalinese.ttf
assets/fonts/NotoSansSundanese.ttf
assets/fonts/NotoSansBatak.ttf
assets/fonts/NotoSansBuginese.ttf
assets/fonts/OFL.txt                 lisensi font
src/com/apkaja/aksara/Aksara.java    mesin transliterasi (murni Java)
src/com/apkaja/aksara/MainActivity.java
```

## Font pihak ketiga

Font aksara di `assets/fonts/` berasal dari proyek **Noto Sans** (Google Fonts, `google/fonts`) dan dilisensikan di bawah **SIL Open Font License 1.1** — lihat `assets/fonts/OFL.txt`. Font TTF variabel telah diinstansiasi statis (wght 500) agar kompatibel dengan Android 7–8.

## English

**Aksara Nusantara** converts Latin text to and from five Indonesian traditional scripts — Javanese, Balinese, Sundanese, Batak (Toba) and Lontara (Bugis) — fully offline, with bundled Noto script fonts (SIL OFL 1.1). No ads, no permissions, no network. Rule-based Unicode transliteration; Batak has no native /k/ letter (written with *ha*) and Lontara has no virama (final consonants are omitted).

## Lisensi

Kode: [MIT](LICENSE) © 2026 APK Aja (apkaja.com).
Font: SIL Open Font License 1.1 (`assets/fonts/OFL.txt`).