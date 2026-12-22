# maibaoo talk — Android (Kotlin + Jetpack Compose)

**Speak freely. Anywhere.**  
Oflayn-öncəlikli (offline-first), istəyə görə (on-demand) yüklənən dil paketləri ilə **maibaoo talk** Android tətbiqi.

## Xüsusiyyətlər
- **Brend identikliyi:** `#F54A00` (Primary), `#FFF5E5` (Background), `#171717` (Text)
- **Tərcümə ekranı:** AZ ↔ CN (və digər dillər), pinyin/oxunuş sətiri, `Kamera`, `Danış`, `Söhbət` düymələri
- **Canlı danışıq rejimi:** İki tərəfli səsli dialoq kartları (yuxarıda qara `#171717`, aşağıda narıncı `#F54A00` mikrofon)
- **Dil paketləri meneceri:** Bütün dillər birdən yüklənmir — yalnız seçilən dil yüklənir (`PackDownloadManager.kt`)
- **Mühərrik infrastrukturu:** `NllbCTranslate2Engine.kt` (`azj_Latn` daxil 200 dil üçün NLLB-200 + CTranslate2 `int8` körpüsü)
- **Avtomatik APK yığımı:** `.github/workflows/android-apk.yml` (GitHub-a `push` edəndə APK avtomatik yığılır)

## Vacib Qeydlər
1. **Google ML Kit** on-device tərcümə siyahısında Azərbaycan dili yoxdur; buna görə arxitektura **NLLB-200 (`azj_Latn`) + CTranslate2 (`int8`)** üzərində qurulub.
2. **Lisenziya:** `facebook/nllb-200-distilled-600M` modeli `CC BY-NC 4.0` lisenziyası altındadır (tədqiqat və qeyri-kommersiya istifadəsi). Kommersiya məhsulu üçün uyğun lisenziyalı model seçilməlidir.
3. İlkin APK demo ifadə bazası ilə dərhal açılır. Tam neyron oflayn tərcümə üçün `scripts/convert_nllb_int8.py` ilə `model.bin` yaradıb JNI kitabxanası (`libmaibaoo_ct2_jni.so`) və CDN URL qoşulmalıdır.

## GitHub-a Yükləmə
```bash
git init
git add .
git commit -m "Initial commit: maibaoo talk Android app"
git branch -M main
git remote add origin https://github.com/ISTIFADECI/maibaoo-talk.git
git push -u origin main
```

Push etdikdən sonra GitHub-da **Actions** bölməsindən hazır `app-debug.apk` faylını yükləyə bilərsən.
