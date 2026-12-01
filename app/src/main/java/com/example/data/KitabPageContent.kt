package com.example.data

data class KitabSheetData(
    val page: Int,
    val arabicHeader: String,
    val arabicLines: List<String>,
    val transliteration: String,
    val notes: String,
)

object KitabPageContent {
    private val sheets: Map<Int, KitabSheetData> = mapOf(
        1 to KitabSheetData(
            page = 1,
            arabicHeader = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
            arabicLines = listOf(
                "كِتَابُ الصَّلَوَاتِ",
                "رُوْتِيْنَانْ مَالَمْ مِڠْڬُوْ",
                "اَللّٰهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلٰى سَيِّدِنَا مُحَمَّدٍ",
            ),
            transliteration = "KITAB SHOLAWAT RUTINAN MALAM MINGGU",
            notes = "Karya Pondok Mandiri & Karya Santri Mandiri · Edisi Lembaran Kertas",
        ),
        2 to KitabSheetData(
            page = 2,
            arabicHeader = "سُوْرَةُ يٰسٓ",
            arabicLines = listOf(
                "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                "يٰسٓ ۝١ وَالْقُرْاٰنِ الْحَكِيْمِ ۝٢ اِنَّكَ لَمِنَ الْمُرْسَلِيْنَ ۝٣",
                "عَلٰى صِرَاطٍ مُّسْتَقِيْمٍ ۝٤ تَنْزِيْلَ الْعَزِيْزِ الرَّحِيْمِ ۝٥",
                "لِتُنْذِرَ قَوْمًا مَّآ اُنْذِرَ اٰبَاۤؤُهُمْ فَهُمْ غٰفِلُوْنَ ۝٦",
            ),
            transliteration = "Yasin · Wal-Qur'anil hakim · Innaka laminal mursalin · 'Ala shirathim mustaqim",
            notes = "Surah Yasin Ayat 1–10 · Pembukaan bacaan Yasin berjamaah",
        ),
        3 to KitabSheetData(
            page = 3,
            arabicHeader = "سُوْرَةُ يٰسٓ (١١–٢١)",
            arabicLines = listOf(
                "اِنَّا نَحْنُ نُحْيِ الْمَوْتٰى وَنَكْتُبُ مَا قَدَّمُوْا وَاٰثَارَهُمْ ۝١٢",
                "وَاضْرِبْ لَهُمْ مَّثَلًا اَصْحٰبَ الْقَرْيَةِ اِذْ جَاۤءَهَا الْمُرْسَلُوْنَ ۝١٣",
                "قَالُوْا رَبُّنَا يَعْلَمُ اِنَّآ اِلَيْكُمْ لَمُرْسَلُوْنَ ۝١٦",
            ),
            transliteration = "Inna nahnu nuhyil mauta wa naktubu ma qaddamu wa atsarahum",
            notes = "Kisah Ashabul Qaryah dan keteguhan para utusan Allah",
        ),
        4 to KitabSheetData(
            page = 4,
            arabicHeader = "سُوْرَةُ يٰسٓ (٢٢–٣٢)",
            arabicLines = listOf(
                "وَمَا لِيَ لَآ اَعْبُدُ الَّذِيْ فَطَرَنِيْ وَاِلَيْهِ تُرْجَعُوْنَ ۝٢٢",
                "قِيْلَ ادْخُلِ الْجَنَّةَ ۗ قَالَ يٰلَيْتَ قَوْمِيْ يَعْلَمُوْنَ ۝٢٦",
                "بِمَا غَفَرَ لِيْ رَبِّيْ وَجَعَلَنِيْ مِنَ الْمُكْرَمِيْنَ ۝٢٧",
            ),
            transliteration = "Wa ma liya la a'budul-ladzi fatharani wa ilaihi turja'un",
            notes = "Doa dan kesaksian hamba yang beriman serta kemuliaan di sisi Allah",
        ),
        5 to KitabSheetData(
            page = 5,
            arabicHeader = "سُوْرَةُ يٰسٓ (٣٣–٤٣)",
            arabicLines = listOf(
                "وَاٰيَةٌ لَّهُمُ الْاَرْضُ الْمَيْتَةُ اَحْيَيْنٰهَا وَاَخْرَجْنَا مِنْهَا حَبًّا ۝٣٣",
                "سُبْحٰنَ الَّذِيْ خَلَقَ الْاَزْوَاجَ كُلَّهَا مِمَّا تُنْۢبِتُ الْاَرْضُ ۝٣٦",
                "وَالْقَمَرَ قَدَّرْنٰهُ مَنَازِلَ حَتّٰى عَادَ كَالْعُرْجُوْنِ الْقَدِيْمِ ۝٣٩",
            ),
            transliteration = "Subhanal-ladzi khalaqal azwaja kullaha mimma tunbitul ardhu",
            notes = "Tanda-tanda kebesaran Allah pada bumi, matahari, bulan, dan lautan",
        ),
        6 to KitabSheetData(
            page = 6,
            arabicHeader = "سُوْرَةُ يٰسٓ (٤٤–٥٣)",
            arabicLines = listOf(
                "وَنُفِخَ فِى الصُّوْرِ فَاِذَا هُمْ مِّنَ الْاَجْدَاثِ اِلٰى رَبِّهِمْ يَنْسِلُوْنَ ۝٥١",
                "قَالُوْا يٰوَيْلَنَا مَنْۢ بَعَثَنَا مِنْ مَّرْقَدِنَا ۗ هٰذَا مَا وَعَدَ الرَّحْمٰنُ ۝٥٢",
            ),
            transliteration = "Wa nufikha fish-shuri fa idza hum minal ajdatsi ila rabbihim yansilun",
            notes = "Peringatan tiupan sangkakala dan kebangkitan seluruh makhluk",
        ),
        7 to KitabSheetData(
            page = 7,
            arabicHeader = "سُوْرَةُ يٰسٓ (٥٤–٦٥)",
            arabicLines = listOf(
                "اِنَّ اَصْحٰبَ الْجَنَّةِ الْيَوْمَ فِيْ شُغُلٍ فٰكِهُوْنَ ۝٥٥",
                "سَلٰمٌ قَوْلًا مِّنْ رَّبٍّ رَّحِيْمٍ ۝٥٨",
                "اَلَمْ اَعْهَدْ اِلَيْكُمْ يٰبَنِيْٓ اٰدَمَ اَنْ لَّا تَعْبُدُوا الشَّيْطٰنَ ۝٦٠",
            ),
            transliteration = "Salamun qaulam mir rabbir rahim (dibaca penuh kekhusyukan)",
            notes = "Ucapan salam penuh rahmat dari Tuhan Yang Maha Penyayang",
        ),
        8 to KitabSheetData(
            page = 8,
            arabicHeader = "سُوْرَةُ يٰسٓ (٦٦–٧٦)",
            arabicLines = listOf(
                "وَمَنْ نُّعَمِّرْهُ نُنَكِّسْهُ فِى الْخَلْقِ ۗ اَفَلَا يَعْقِلُوْنَ ۝٦٨",
                "فَلَا يَحْزُنْكَ قَوْلُهُمْ ۘ اِنَّا نَعْلَمُ مَا يُسِرُّوْنَ وَمَا يُعْلِنُوْنَ ۝٧٦",
            ),
            transliteration = "Fala yahzunka qauluhum inna na'lamu ma yusirruna wa ma yu'linun",
            notes = "Peringatan usia manusia dan bukti penciptaan alam semesta",
        ),
        9 to KitabSheetData(
            page = 9,
            arabicHeader = "سُوْرَةُ يٰسٓ (٧٧–٨٣)",
            arabicLines = listOf(
                "اِنَّمَآ اَمْرُهٗٓ اِذَآ اَرَادَ شَيْـًٔا اَنْ يَّقُوْلَ لَهٗ كُنْ فَيَكُوْنُ ۝٨٢",
                "فَسُبْحٰنَ الَّذِيْ بِيَدِهٖ مَلَكُوْتُ كُلِّ شَيْءٍ وَّاِلَيْهِ تُرْجَعُوْنَ ۝٨٣",
            ),
            transliteration = "Innama amruhu idza arada syai-an ay yaqula lahu kun fayakun",
            notes = "Penutup Surah Yasin · Maha Suci Allah Pemilik segala kerajaan",
        ),
        10 to KitabSheetData(
            page = 10,
            arabicHeader = "بَدْءُ التَّهْلِيْلِ",
            arabicLines = listOf(
                "اَلْفَاتِحَةُ اِلٰى حَضْرَةِ النَّبِيِّ الْمُصْطَفٰى مُحَمَّدٍ ﷺ",
                "قُلْ هُوَ اللّٰهُ اَحَدٌ ۝١ اَللّٰهُ الصَّمَدُ ۝٢ (٣×)",
                "قُلْ اَعُوْذُ بِرَبِّ الْفَلَقِ ۝١ لَآ اِلٰهَ اِلَّا اللّٰهُ وَاللّٰهُ اَكْبَرُ",
            ),
            transliteration = "Al-Fatihah, Surah Al-Ikhlas (3x), dan Surah Al-Falaq",
            notes = "Pembuka rangkaian Tahlil dan pengiriman doa kepada ahli kubur",
        ),
        11 to KitabSheetData(
            page = 11,
            arabicHeader = "رَنْكَائِيَانُ التَّهْلِيْلِ",
            arabicLines = listOf(
                "قُلْ اَعُوْذُ بِرَبِّ النَّاسِ ۝١ مَلِكِ النَّاسِ ۝٢ اِلٰهِ النَّاسِ ۝٣",
                "الٓمّٓ ۝١ ذٰلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيْهِ ۛ هُدًى لِّلْمُتَّقِيْنَ ۝٢",
                "الَّذِيْنَ يُؤْمِنُوْنَ بِالْغَيْبِ وَيُقِيْمُوْنَ الصَّلٰوةَ ۝٣",
            ),
            transliteration = "Surah An-Nas, Al-Fatihah, dan awal Surah Al-Baqarah ayat 1–3",
            notes = "Rangkaian bacaan Tahlil awal sebelum Ayat Kursi",
        ),
        12 to KitabSheetData(
            page = 12,
            arabicHeader = "اٰيَةُ الْكُرْسِيِّ",
            arabicLines = listOf(
                "اَللّٰهُ لَآ اِلٰهَ اِلَّا هُوَۚ اَلْحَيُّ الْقَيُّوْمُ ۚ لَا تَأْخُذُهٗ سِنَةٌ وَّلَا نَوْمٌ",
                "لَهٗ مَا فِى السَّمٰوٰتِ وَمَا فِى الْاَرْضِ ۗ مَنْ ذَا الَّذِيْ يَشْفَعُ عِنْدَهٗٓ اِلَّا بِاِذْنِهٖ",
                "وَسِعَ كُرْسِيُّهُ السَّمٰوٰتِ وَالْاَرْضَ ۚ وَلَا يَـُٔوْدُهٗ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيْمُ",
            ),
            transliteration = "Allahu la ilaha illa huwal hayyul qayyum · Ayat Kursi & Al-Baqarah 284–285",
            notes = "Bacaan inti Tahlil untuk perlindungan dan penguatan tauhid",
        ),
        13 to KitabSheetData(
            page = 13,
            arabicHeader = "صَلَوَاتُ النَّبِيِّ",
            arabicLines = listOf(
                "اِرْحَمْنَا يَآ اَرْحَمَ الرَّاحِمِيْنَ ۞ اِرْحَمْنَا يَآ اَرْحَمَ الرَّاحِمِيْنَ",
                "اِنَّ اللّٰهَ وَمَلٰۤىِٕكَتَهٗ يُصَلُّوْنَ عَلَى النَّبِيِّ ۗ يٰٓاَيُّهَا الَّذِيْنَ اٰمَنُوْا صَلُّوْا عَلَيْهِ",
                "وَسَلِّمُوْا تَسْلِيْمًا",
            ),
            transliteration = "Ya Arhamar Rahimin · Innallaha wa malaikatahu yushalluna 'alan Nabi",
            notes = "Penutup ayat-ayat Al-Baqarah dan pengantar sholawat atas Nabi ﷺ",
        ),
        14 to KitabSheetData(
            page = 14,
            arabicHeader = "اَفْضَلُ الصَّلَوَاتِ",
            arabicLines = listOf(
                "اَللّٰهُمَّ صَلِّ اَفْضَلَ صَلَاةٍ عَلٰى اَسْعَدِ مَخْلُوْقَاتِكَ نُوْرِ الْهُدٰى",
                "سَيِّدِنَا وَمَوْلَانَا مُحَمَّدٍ وَّعَلٰى اٰلِ سَيِّدِنَا مُحَمَّدٍ",
                "حَبِيْبِ اللّٰهِ ۞ شَمْسِ الضُّحٰى ۞ بَدْرِ الدُّجٰى",
            ),
            transliteration = "Allahumma shalli afdhala sholatin 'ala as'adi makhluqatika nuril huda",
            notes = "Sholawat Afdhala Sholatin · Habibillah · Syamsidh Dhuha · Badrid Duja",
        ),
        15 to KitabSheetData(
            page = 15,
            arabicHeader = "اَلْاِسْتِغْفَارُ وَالذِّكْرُ",
            arabicLines = listOf(
                "اَسْتَغْفِرُ اللّٰهَ الْعَظِيْمَ (٣×)",
                "اَفْضَلُ الذِّكْرِ فَاعْلَمْ اَنَّهٗ لَآ اِلٰهَ اِلَّا اللّٰهُ",
                "لَآ اِلٰهَ اِلَّا اللّٰهُ (١٠٠×) ۞ مُحَمَّدٌ رَّسُوْلُ اللّٰهِ ﷺ",
            ),
            transliteration = "Astaghfirullahal 'azhim · La ilaha illallah (100 kali)",
            notes = "Dzikir tahlil seratus kali dilanjutkan doa tahlil dan Al-Fatihah",
        ),
        16 to KitabSheetData(
            page = 16,
            arabicHeader = "صَلَوَاتُ النَّارِيَّةِ",
            arabicLines = listOf(
                "اَللّٰهُمَّ صَلِّ صَلَاةً كَامِلَةً وَسَلِّمْ سَلَامًا تَامًّا عَلٰى سَيِّدِنَا مُحَمَّدٍ",
                "الَّذِيْ تَنْحَلُّ بِهِ الْعُقَدُ وَتَنْفَرِجُ بِهِ الْكُرَبُ وَتُقْضٰى بِهِ الْحَوَاۤئِجُ",
                "وَتُنَالُ بِهِ الرَّغَاۤئِبُ وَحُسْنُ الْخَوَاتِمِ وَيُسْتَسْقَى الْغَمَامُ بِوَجْهِهِ الْكَرِيْمِ",
            ),
            transliteration = "Allahumma shalli sholatan kamilatan wa sallim salaman tamman 'ala Sayyidina Muhammad",
            notes = "Sholawat Nariyah & pembuka bacaan Maulid Diba'/Simtudduror",
        ),
        17 to KitabSheetData(
            page = 17,
            arabicHeader = "مَحَلُّ الْقِيَامِ (١)",
            arabicLines = listOf(
                "يَا نَبِيْ سَلَامٌ عَلَيْكَ ۞ يَا رَسُوْلُ سَلَامٌ عَلَيْكَ",
                "يَا حَبِيْبُ سَلَامٌ عَلَيْكَ ۞ صَلَوَاتُ اللّٰهِ عَلَيْكَ",
                "اَشْرَقَ الْكَوْنُ ابْتِهَاجًا ۞ بِوُجُوْدِ الْمُصْطَفٰى اَحْمَدْ",
            ),
            transliteration = "Ya Nabi salam 'alaika · Ya Rasul salam 'alaika · Asyraqal kaunubtihaja",
            notes = "Mahallul Qiyam Bagian 1 · Jamaah berdiri penuh takdzim dan cinta",
        ),
        18 to KitabSheetData(
            page = 18,
            arabicHeader = "مَحَلُّ الْقِيَامِ (٢)",
            arabicLines = listOf(
                "مَرْحَبًا يَا نُوْرَ الْعَيْنِ ۞ مَرْحَبًا جَدَّ الْحُسَيْنِ",
                "مَرْحَبًا يَا مَرْحَبًا ۞ يَا رَسُوْلَ اللّٰهِ اَهْلًا",
                "بِكَ اِنَّا بِكَ نَسْعَدْ ۞ وَبِجَاهِكَ يَا اِلٰهِيْ",
            ),
            transliteration = "Marhaban ya nurul 'aini · Marhaban jaddal Husaini",
            notes = "Mahallul Qiyam Bagian 2 · Lantunan marhaban menyambut kelahiran Nabi ﷺ",
        ),
        19 to KitabSheetData(
            page = 19,
            arabicHeader = "طَلَعَ الْبَدْرُ عَلَيْنَا",
            arabicLines = listOf(
                "رَبِّ فَاغْفِرْ لِيْ ذُنُوْبِيْ ۞ بِبَرْكَةِ الْهَادِيْ مُحَمَّدْ",
                "طَلَعَ الْبَدْرُ عَلَيْنَا ۞ مِنْ ثَنِيَّاتِ الْوَدَاعِ",
                "وَجَبَ الشُّكْرُ عَلَيْنَا ۞ مَا دَعَا لِلّٰهِ دَاعٍ",
            ),
            transliteration = "Rabbi faghfirli dzunubi · Thola'al badru 'alaina min tsaniyyatil wada'",
            notes = "Penutup Mahallul Qiyam & Qosidah Thola'al Badru 'Alaina",
        ),
        20 to KitabSheetData(
            page = 20,
            arabicHeader = "قَصِيْدَةُ عِبَادَ اللّٰهِ",
            arabicLines = listOf(
                "عِبَادَ اللّٰهِ رِجَالَ اللّٰهِ ۞ اَغِيْثُوْنَا لِاَجْلِ اللّٰهِ",
                "وَكُوْنُوْا عَوْنَنَا لِلّٰهِ ۞ عَسٰى نَحْظٰى بِفَضْلِ اللّٰهِ",
                "اَللّٰهُمَّ اغْفِرْ لِلْمُؤْمِنِيْنَ وَالْمُؤْمِنَاتِ ۞ اٰمِيْنَ يَا رَبَّ الْعَالَمِيْنَ",
            ),
            transliteration = "'Ibadallah rijalallah aghitsuna li-ajlillah · Doa Ummat & Penutup",
            notes = "Penutup Rutinan Malam Minggu · Karya Pondok Mandiri & Karya Santri Mandiri",
        ),
    )

    fun forPage(page: Int): KitabSheetData {
        return sheets[page] ?: KitabSheetData(
            page = page,
            arabicHeader = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
            arabicLines = listOf("اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ"),
            transliteration = "",
            notes = "",
        )
    }
}
