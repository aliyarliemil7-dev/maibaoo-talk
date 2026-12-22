package com.maibaoo.talk.data

object LanguageCatalog {
    val all: List<LanguagePack> = listOf(
        LanguagePack("az", "AZ", "az-AZ", "Azərbaycan", "Azərbaycanca", "Qafqaz & Türk", 31, mlKitSupported = false),
        LanguagePack("zh", "CN", "zh-CN", "Çin (Sadələşmiş)", "简体中文", "Asiya", 34, mlKitSupported = true),
        LanguagePack("en", "EN", "en-US", "İngilis", "English", "Avropa", 28, mlKitSupported = true),
        LanguagePack("tr", "TR", "tr-TR", "Türk", "Türkçe", "Qafqaz & Türk", 29, mlKitSupported = true),
        LanguagePack("ru", "RU", "ru-RU", "Rus", "Русский", "Avropa", 32, mlKitSupported = true),
        LanguagePack("de", "DE", "de-DE", "Alman", "Deutsch", "Avropa", 30, mlKitSupported = true),
        LanguagePack("fr", "FR", "fr-FR", "Fransız", "Français", "Avropa", 29, mlKitSupported = true),
        LanguagePack("es", "ES", "es-ES", "İspan", "Español", "Avropa", 27, mlKitSupported = true),
        LanguagePack("ar", "AR", "ar-SA", "Ərəb", "العربية", "Yaxın Şərq", 35, mlKitSupported = true),
        LanguagePack("fa", "FA", "fa-IR", "Fars", "فارسی", "Yaxın Şərq", 32, mlKitSupported = true),
        LanguagePack("ka", "KA", "ka-GE", "Gürcü", "ქართული", "Qafqaz & Türk", 33, mlKitSupported = true),
        LanguagePack("ja", "JA", "ja-JP", "Yapon", "日本語", "Asiya", 36, mlKitSupported = true),
        LanguagePack("ko", "KO", "ko-KR", "Koreya", "한국어", "Asiya", 35, mlKitSupported = true),
        LanguagePack("it", "IT", "it-IT", "İtalyan", "Italiano", "Avropa", 28, mlKitSupported = true),
        LanguagePack("pt", "PT", "pt-PT", "Portuqal", "Português", "Avropa", 26, mlKitSupported = true),
        LanguagePack("uk", "UK", "uk-UA", "Ukrayna", "Українська", "Avropa", 31, mlKitSupported = true),
        LanguagePack("pl", "PL", "pl-PL", "Polyak", "Polski", "Avropa", 29, mlKitSupported = true),
        LanguagePack("nl", "NL", "nl-NL", "Holland", "Nederlands", "Avropa", 24, mlKitSupported = true),
        LanguagePack("sv", "SV", "sv-SE", "İsveç", "Svenska", "Avropa", 23, mlKitSupported = true),
        LanguagePack("el", "EL", "el-GR", "Yunan", "Ελληνικά", "Avropa", 30, mlKitSupported = true),
        LanguagePack("hi", "HI", "hi-IN", "Hind", "हिन्दी", "Asiya", 34, mlKitSupported = true),
        LanguagePack("ur", "UR", "ur-PK", "Urdu", "اردو", "Asiya", 34, mlKitSupported = true),
        LanguagePack("he", "HE", "he-IL", "İvrit", "עברית", "Yaxın Şərq", 31, mlKitSupported = true),
        LanguagePack("th", "TH", "th-TH", "Tay", "ไทย", "Asiya", 33, mlKitSupported = true),
        LanguagePack("vi", "VI", "vi-VN", "Vyetnam", "Tiếng Việt", "Asiya", 30, mlKitSupported = true)
    )

    fun byCode(code: String): LanguagePack = all.firstOrNull { it.code == code } ?: all.first()
}
