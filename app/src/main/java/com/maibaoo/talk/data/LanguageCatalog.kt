package com.maibaoo.talk.data

/**
 * NLLB-200 FLORES-200 language codes including Azerbaijani (azj_Latn).
 * Packs are downloaded individually on demand — never bundled all at once.
 */
object LanguageCatalog {
    val all: List<LanguagePack> = listOf(
        LanguagePack("az", "AZ", "azj_Latn", "Azərbaycan", "Azərbaycanca", "Qafqaz & Türk", 31),
        LanguagePack("zh", "CN", "zho_Hans", "Çin (Sadələşmiş)", "简体中文", "Asiya", 42),
        LanguagePack("en", "EN", "eng_Latn", "İngilis", "English", "Avropa", 28),
        LanguagePack("tr", "TR", "tur_Latn", "Türk", "Türkçe", "Qafqaz & Türk", 29),
        LanguagePack("ru", "RU", "rus_Cyrl", "Rus", "Русский", "Avropa", 34),
        LanguagePack("de", "DE", "deu_Latn", "Alman", "Deutsch", "Avropa", 32),
        LanguagePack("fr", "FR", "fra_Latn", "Fransız", "Français", "Avropa", 31),
        LanguagePack("es", "ES", "spa_Latn", "İspan", "Español", "Avropa", 27),
        LanguagePack("ar", "AR", "arb_Arab", "Ərəb", "العربية", "Yaxın Şərq", 36),
        LanguagePack("fa", "FA", "pes_Arab", "Fars", "فارسی", "Yaxın Şərq", 33),
        LanguagePack("ka", "KA", "kat_Geor", "Gürcü", "ქართული", "Qafqaz & Türk", 35),
        LanguagePack("ja", "JA", "jpn_Jpan", "Yapon", "日本語", "Asiya", 41),
        LanguagePack("ko", "KO", "kor_Hang", "Koreya", "한국어", "Asiya", 39),
        LanguagePack("it", "IT", "ita_Latn", "İtalyan", "Italiano", "Avropa", 28),
        LanguagePack("pt", "PT", "por_Latn", "Portuqal", "Português", "Avropa", 26),
        LanguagePack("uk", "UK", "ukr_Cyrl", "Ukrayna", "Українська", "Avropa", 33),
        LanguagePack("kk", "KK", "kaz_Cyrl", "Qazax", "Қазақша", "Qafqaz & Türk", 32),
        LanguagePack("uz", "UZ", "uzn_Latn", "Özbək", "O‘zbekcha", "Qafqaz & Türk", 30),
        LanguagePack("ky", "KY", "kir_Cyrl", "Qırğız", "Кыргызча", "Qafqaz & Türk", 31),
        LanguagePack("pl", "PL", "pol_Latn", "Polyak", "Polski", "Avropa", 29),
        LanguagePack("nl", "NL", "nld_Latn", "Holland", "Nederlands", "Avropa", 24),
        LanguagePack("sv", "SV", "swe_Latn", "İsveç", "Svenska", "Avropa", 23),
        LanguagePack("el", "EL", "ell_Grek", "Yunan", "Ελληνικά", "Avropa", 30),
        LanguagePack("hi", "HI", "hin_Deva", "Hind", "हिन्दी", "Asiya", 38),
        LanguagePack("ur", "UR", "urd_Arab", "Urdu", "اردو", "Asiya", 37),
        LanguagePack("he", "HE", "heb_Hebr", "İvrit", "עברית", "Yaxın Şərq", 31),
        LanguagePack("th", "TH", "tha_Thai", "Tay", "ไทย", "Asiya", 36),
        LanguagePack("vi", "VI", "vie_Latn", "Vyetnam", "Tiếng Việt", "Asiya", 30)
    )

    fun byCode(code: String): LanguagePack = all.firstOrNull { it.code == code } ?: all.first()
    val totalCatalogMB: Int = all.sumOf { it.sizeMB }
}
