package com.example.model

data class PageSectionMeta(
    val page: Int,
    val title: String,
    val chapter: String,
    val subtitle: String,
)

data class QuickChapterLink(
    val label: String,
    val page: Int,
)

enum class ViewMode {
    SINGLE,
    SPREAD,
}

object BookCatalog {
    val sections: List<PageSectionMeta> = listOf(
        PageSectionMeta(
            page = 1,
            title = "Sampul Kitab Sholawat",
            chapter = "Sampul",
            subtitle = "Karya Pondok Mandiri · Rutinan Malam Minggu",
        ),
        PageSectionMeta(
            page = 2,
            title = "Surah Yasin & Tahlil (Ayat 1–10)",
            chapter = "Surah Yasin",
            subtitle = "Bismillahirrahmanirrahim · Yasin",
        ),
        PageSectionMeta(
            page = 3,
            title = "Surah Yasin (Ayat 11–21)",
            chapter = "Surah Yasin",
            subtitle = "Kisah Ashabul Qaryah",
        ),
        PageSectionMeta(
            page = 4,
            title = "Surah Yasin (Ayat 22–32)",
            chapter = "Surah Yasin",
            subtitle = "Doa & Kesaksian Para Rasul",
        ),
        PageSectionMeta(
            page = 5,
            title = "Surah Yasin (Ayat 33–43)",
            chapter = "Surah Yasin",
            subtitle = "Tanda-tanda Kekuasaan Allah",
        ),
        PageSectionMeta(
            page = 6,
            title = "Surah Yasin (Ayat 44–53)",
            chapter = "Surah Yasin",
            subtitle = "Sangkakala & Hari Kebangkitan",
        ),
        PageSectionMeta(
            page = 7,
            title = "Surah Yasin (Ayat 54–65)",
            chapter = "Surah Yasin",
            subtitle = "Salamun Qaulan min Rabbir Rahim",
        ),
        PageSectionMeta(
            page = 8,
            title = "Surah Yasin (Ayat 66–76)",
            chapter = "Surah Yasin",
            subtitle = "Peringatan & Bukti Penciptaan",
        ),
        PageSectionMeta(
            page = 9,
            title = "Surah Yasin (Ayat 77–83)",
            chapter = "Surah Yasin",
            subtitle = "Kun Fayakun · Penutup Surah Yasin",
        ),
        PageSectionMeta(
            page = 10,
            title = "Al-Fatihah, Al-Ikhlas & Al-Falaq",
            chapter = "Tahlil",
            subtitle = "Pembuka Tahlil · Bacaan 3 Kali",
        ),
        PageSectionMeta(
            page = 11,
            title = "An-Nas, Al-Fatihah & Al-Baqarah 1–3",
            chapter = "Tahlil",
            subtitle = "Rangkaian Tahlil Awal",
        ),
        PageSectionMeta(
            page = 12,
            title = "Ayat Kursi & Al-Baqarah 284–285",
            chapter = "Tahlil",
            subtitle = "Allahu La Ilaha Illa Huwal Hayyul Qayyum",
        ),
        PageSectionMeta(
            page = 13,
            title = "Penutup Al-Baqarah & Sholawat Nabi",
            chapter = "Tahlil",
            subtitle = "Ya Arhamar Rahimin · Innallaha wa Malaikatahu",
        ),
        PageSectionMeta(
            page = 14,
            title = "Sholawat Afdhala Sholatin",
            chapter = "Tahlil",
            subtitle = "Habibillah · Syamsidh Dhuha · Badrid Duja",
        ),
        PageSectionMeta(
            page = 15,
            title = "Istighfar, Dzikir Tahlil 100x & Fatihah",
            chapter = "Tahlil",
            subtitle = "La Ilaha Illallah (100 Kali)",
        ),
        PageSectionMeta(
            page = 16,
            title = "Sholawat Nariyah & Maulid",
            chapter = "Sholawat Nariyah",
            subtitle = "Allahumma Shalli Sholatan Kamilatan",
        ),
        PageSectionMeta(
            page = 17,
            title = "Mahallul Qiyam (Bagian 1)",
            chapter = "Mahallul Qiyam",
            subtitle = "Ya Nabi Salam 'Alaika · Asyraqal Kaunu",
        ),
        PageSectionMeta(
            page = 18,
            title = "Mahallul Qiyam (Bagian 2)",
            chapter = "Mahallul Qiyam",
            subtitle = "Marhaban Ya Nurul 'Aini · Marhaban Jaddal Husaini",
        ),
        PageSectionMeta(
            page = 19,
            title = "Mahallul Qiyam & Thola'al Badru",
            chapter = "Mahallul Qiyam",
            subtitle = "Rabbi Faghfirli Dzunubi · Thola'al Badru 'Alaina",
        ),
        PageSectionMeta(
            page = 20,
            title = "Doa Ummat & Qosidah 'Ibadallah",
            chapter = "Mahallul Qiyam",
            subtitle = "'Ibadallah Rijalallah · Penutup",
        ),
    )

    val quickChapters: List<QuickChapterLink> = listOf(
        QuickChapterLink(label = "Sampul", page = 1),
        QuickChapterLink(label = "Yasin", page = 2),
        QuickChapterLink(label = "Tahlil", page = 10),
        QuickChapterLink(label = "Nariyah", page = 16),
        QuickChapterLink(label = "Mahallul Qiyam", page = 17),
    )

    fun getSpreadPages(page: Int, mode: ViewMode, numPages: Int): List<Int> {
        val safeTotal = numPages.coerceAtLeast(1)
        val safePage = page.coerceIn(1, safeTotal)
        if (mode == ViewMode.SINGLE) {
            return listOf(safePage)
        }
        if (safePage == 1) {
            return listOf(1)
        }
        if (safePage == safeTotal && safeTotal % 2 == 0) {
            return listOf(safeTotal)
        }
        val left = if (safePage % 2 == 0) safePage else safePage - 1
        val right = left + 1
        if (right <= safeTotal && !(right == safeTotal && safeTotal % 2 == 0)) {
            return listOf(left, right)
        }
        if (right <= safeTotal && safeTotal == 20 && left == 18) {
            return listOf(18, 19)
        }
        return listOf(left)
    }

    fun getSectionMeta(page: Int): PageSectionMeta {
        return sections.getOrElse((page - 1).coerceIn(0, sections.lastIndex)) {
            sections.first()
        }
    }
}
