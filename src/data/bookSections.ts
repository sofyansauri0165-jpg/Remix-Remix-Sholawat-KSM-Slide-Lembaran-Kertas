export interface PageSectionMeta {
  page: number;
  title: string;
  chapter: string;
  subtitle: string;
  arabicHeader: string;
  arabicLines: string[];
  transliteration: string;
  notes: string;
}

export interface ChapterTheme {
  bgImage: string;
  primaryColor: string;
  goldColor: string;
  softTint: string;
}

export const BOOK_SECTIONS: PageSectionMeta[] = [
  {
    page: 1,
    title: 'Sampul Kitab Sholawat',
    chapter: 'Sampul',
    subtitle: 'Karya Pondok Mandiri · Rutinan Malam Minggu',
    arabicHeader: 'بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ',
    arabicLines: ['كِتَابُ الصَّلَوَاتِ'],
    transliteration: 'KITAB SHOLAWAT RUTINAN MALAM MINGGU',
    notes: 'Karya Pondok Mandiri & Karya Santri Mandiri',
  },
  {
    page: 2,
    title: 'Surah Yasin & Tahlil (Ayat 1–10)',
    chapter: 'Surah Yasin',
    subtitle: 'Bismillahirrahmanirrahim · Yasin',
    arabicHeader: 'سُوْرَةُ يٰسٓ',
    arabicLines: [
      'بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ',
      'يٰسٓ ۝١ وَالْقُرْاٰنِ الْحَكِيْمِ ۝٢ اِنَّكَ لَمِنَ الْمُرْسَلِيْنَ ۝٣',
      'عَلٰى صِرَاطٍ مُّسْتَقِيْمٍ ۝٤ تَنْزِيْلَ الْعَزِيْزِ الرَّحِيْمِ ۝٥',
    ],
    transliteration: "Yasin · Wal-Qur'anil hakim · Innaka laminal mursalin",
    notes: 'Surah Yasin Ayat 1–10 · Pembukaan bacaan Yasin berjamaah',
  },
  {
    page: 3,
    title: 'Surah Yasin (Ayat 11–21)',
    chapter: 'Surah Yasin',
    subtitle: 'Kisah Ashabul Qaryah',
    arabicHeader: 'سُوْرَةُ يٰسٓ (١١–٢١)',
    arabicLines: [
      'اِنَّا نَحْنُ نُحْيِ الْمَوْتٰى وَنَكْتُبُ مَا قَدَّمُوْا وَاٰثَارَهُمْ ۝١٢',
      'وَاضْرِبْ لَهُمْ مَّثَلًا اَصْحٰبَ الْقَرْيَةِ اِذْ جَاۤءَهَا الْمُرْسَلُوْنَ ۝١٣',
      'قَالُوْا رَبُّنَا يَعْلَمُ اِنَّآ اِلَيْكُمْ لَمُرْسَلُوْنَ ۝١٦',
    ],
    transliteration: 'Inna nahnu nuhyil mauta wa naktubu ma qaddamu wa atsarahum',
    notes: 'Kisah Ashabul Qaryah dan keteguhan para utusan Allah',
  },
  {
    page: 4,
    title: 'Surah Yasin (Ayat 22–32)',
    chapter: 'Surah Yasin',
    subtitle: 'Doa & Kesaksian Para Rasul',
    arabicHeader: 'سُوْرَةُ يٰسٓ (٢٢–٣٢)',
    arabicLines: [
      'وَمَا لِيَ لَآ اَعْبُدُ الَّذِيْ فَطَرَنِيْ وَاِلَيْهِ تُرْجَعُوْنَ ۝٢٢',
      'قِيْلَ ادْخُلِ الْجَنَّةَ ۗ قَالَ يٰلَيْتَ قَوْمِيْ يَعْلَمُوْنَ ۝٢٦',
      'بِمَا غَفَرَ لِيْ رَبِّيْ وَجَعَلَنِيْ مِنَ الْمُكْرَمِيْنَ ۝٢٧',
    ],
    transliteration: "Wa ma liya la a'budul-ladzi fatharani wa ilaihi turja'un",
    notes: 'Doa dan kesaksian hamba yang beriman di sisi Allah',
  },
  {
    page: 5,
    title: 'Surah Yasin (Ayat 33–43)',
    chapter: 'Surah Yasin',
    subtitle: 'Tanda-tanda Kekuasaan Allah',
    arabicHeader: 'سُوْرَةُ يٰسٓ (٣٣–٤٣)',
    arabicLines: [
      'وَاٰيَةٌ لَّهُمُ الْاَرْضُ الْمَيْتَةُ اَحْيَيْنٰهَا وَاَخْرَجْنَا مِنْهَا حَبًّا ۝٣٣',
      'سُبْحٰنَ الَّذِيْ خَلَقَ الْاَزْوَاجَ كُلَّهَا مِمَّا تُنْۢبِتُ الْاَرْضُ ۝٣٦',
      'وَالْقَمَرَ قَدَّرْنٰهُ مَنَازِلَ حَتّٰى عَادَ كَالْعُرْجُوْنِ الْقَدِيْمِ ۝٣٩',
    ],
    transliteration: 'Subhanal-ladzi khalaqal azwaja kullaha mimma tunbitul ardhu',
    notes: 'Tanda-tanda kebesaran Allah pada bumi, matahari, dan bulan',
  },
  {
    page: 6,
    title: 'Surah Yasin (Ayat 44–53)',
    chapter: 'Surah Yasin',
    subtitle: 'Sangkakala & Hari Kebangkitan',
    arabicHeader: 'سُوْرَةُ يٰسٓ (٤٤–٥٣)',
    arabicLines: [
      'وَنُفِخَ فِى الصُّوْرِ فَاِذَا هُمْ مِّنَ الْاَجْدَاثِ اِلٰى رَبِّهِمْ يَنْسِلُوْنَ ۝٥١',
      'قَالُوْا يٰوَيْلَنَا مَنْۢ بَعَثَنَا مِنْ مَّرْقَدِنَا ۗ هٰذَا مَا وَعَدَ الرَّحْمٰنُ ۝٥٢',
    ],
    transliteration: 'Wa nufikha fish-shuri fa idza hum minal ajdatsi ila rabbihim yansilun',
    notes: 'Peringatan tiupan sangkakala dan hari kebangkitan',
  },
  {
    page: 7,
    title: 'Surah Yasin (Ayat 54–65)',
    chapter: 'Surah Yasin',
    subtitle: 'Salamun Qaulan min Rabbir Rahim',
    arabicHeader: 'سُوْرَةُ يٰسٓ (٥٤–٦٥)',
    arabicLines: [
      'اِنَّ اَصْحٰبَ الْجَنَّةِ الْيَوْمَ فِيْ شُغُلٍ فٰكِهُوْنَ ۝٥٥',
      'سَلٰمٌ قَوْلًا مِّنْ رَّبٍّ رَّحِيْمٍ ۝٥٨',
      'اَلَمْ اَعْهَدْ اِلَيْكُمْ يٰبَنِيْٓ اٰدَمَ اَنْ لَّا تَعْبُدُوا الشَّيْطٰنَ ۝٦٠',
    ],
    transliteration: 'Salamun qaulam mir rabbir rahim',
    notes: 'Ucapan salam penuh rahmat dari Tuhan Yang Maha Penyayang',
  },
  {
    page: 8,
    title: 'Surah Yasin (Ayat 66–76)',
    chapter: 'Surah Yasin',
    subtitle: 'Peringatan & Bukti Penciptaan',
    arabicHeader: 'سُوْرَةُ يٰسٓ (٦٦–٧٦)',
    arabicLines: [
      'وَمَنْ نُّعَمِّرْهُ نُنَكِّسْهُ فِى الْخَلْقِ ۗ اَفَلَا يَعْقِلُوْنَ ۝٦٨',
      'فَلَا يَحْزُنْكَ قَوْلُهُمْ ۘ اِنَّا نَعْلَمُ مَا يُسِرُّوْنَ وَمَا يُعْلِنُوْنَ ۝٧٦',
    ],
    transliteration: "Fala yahzunka qauluhum inna na'lamu ma yusirruna wa ma yu'linun",
    notes: 'Peringatan usia manusia dan bukti penciptaan alam semesta',
  },
  {
    page: 9,
    title: 'Surah Yasin (Ayat 77–83)',
    chapter: 'Surah Yasin',
    subtitle: 'Kun Fayakun · Penutup Surah Yasin',
    arabicHeader: 'سُوْرَةُ يٰسٓ (٧٧–٨٣)',
    arabicLines: [
      'اِنَّمَآ اَمْرُهٗٓ اِذَآ اَرَادَ شَيْـًٔا اَنْ يَّقُوْلَ لَهٗ كُنْ فَيَكُوْنُ ۝٨٢',
      'فَسُبْحٰنَ الَّذِيْ بِيَدِهٖ مَلَكُوْتُ كُلِّ شَيْءٍ وَّاِلَيْهِ تُرْجَعُوْنَ ۝٨٣',
    ],
    transliteration: 'Innama amruhu idza arada syai-an ay yaqula lahu kun fayakun',
    notes: 'Penutup Surah Yasin · Maha Suci Allah Pemilik segala kerajaan',
  },
  {
    page: 10,
    title: 'Al-Fatihah, Al-Ikhlas & Al-Falaq',
    chapter: 'Tahlil',
    subtitle: 'Pembuka Tahlil · Bacaan 3 Kali',
    arabicHeader: 'بَدْءُ التَّهْلِيْلِ',
    arabicLines: [
      'اَلْفَاتِحَةُ اِلٰى حَضْرَةِ النَّبِيِّ الْمُصْطَفٰى مُحَمَّدٍ ﷺ',
      'قُلْ هُوَ اللّٰهُ اَحَدٌ ۝١ اَللّٰهُ الصَّمَدُ ۝٢ (٣×)',
      'قُلْ اَعُوْذُ بِرَبِّ الْفَلَقِ ۝١ لَآ اِلٰهَ اِلَّا اللّٰهُ وَاللّٰهُ اَكْبَرُ',
    ],
    transliteration: 'Al-Fatihah, Surah Al-Ikhlas (3x), dan Surah Al-Falaq',
    notes: 'Pembuka rangkaian Tahlil dan pengiriman doa kepada ahli kubur',
  },
  {
    page: 11,
    title: 'An-Nas, Al-Fatihah & Al-Baqarah 1–3',
    chapter: 'Tahlil',
    subtitle: 'Rangkaian Tahlil Awal',
    arabicHeader: 'رَنْكَائِيَانُ التَّهْلِيْلِ',
    arabicLines: [
      'قُلْ اَعُوْذُ بِرَبِّ النَّاسِ ۝١ مَلِكِ النَّاسِ ۝٢ اِلٰهِ النَّاسِ ۝٣',
      'الٓمّٓ ۝١ ذٰلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيْهِ ۛ هُدًى لِّلْمُتَّقِيْنَ ۝٢',
      'الَّذِيْنَ يُؤْمِنُوْنَ بِالْغَيْبِ وَيُقِيْمُوْنَ الصَّلٰوةَ ۝٣',
    ],
    transliteration: 'Surah An-Nas, Al-Fatihah, dan awal Surah Al-Baqarah ayat 1–3',
    notes: 'Rangkaian bacaan Tahlil awal sebelum Ayat Kursi',
  },
  {
    page: 12,
    title: 'Ayat Kursi & Al-Baqarah 284–285',
    chapter: 'Tahlil',
    subtitle: 'Allahu La Ilaha Illa Huwal Hayyul Qayyum',
    arabicHeader: 'اٰيَةُ الْكُرْسِيِّ',
    arabicLines: [
      'اَللّٰهُ لَآ اِلٰهَ اِلَّا هُوَۚ اَلْحَيُّ الْقَيُّوْمُ ۚ لَا تَأْخُذُهٗ سِنَةٌ وَّلَا نَوْمٌ',
      'لَهٗ مَا فِى السَّمٰوٰتِ وَمَا فِى الْاَرْضِ ۗ مَنْ ذَا الَّذِيْ يَشْفَعُ عِنْدَهٗٓ اِلَّا بِاِذْنِهٖ',
      'وَسِعَ كُرْسِيُّهُ السَّمٰوٰتِ وَالْاَرْضَ ۚ وَلَا يَـُٔوْدُهٗ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيْمُ',
    ],
    transliteration: 'Allahu la ilaha illa huwal hayyul qayyum · Ayat Kursi & Al-Baqarah 284–285',
    notes: 'Bacaan inti Tahlil untuk perlindungan dan penguatan tauhid',
  },
  {
    page: 13,
    title: 'Penutup Al-Baqarah & Sholawat Nabi',
    chapter: 'Tahlil',
    subtitle: 'Ya Arhamar Rahimin · Innallaha wa Malaikatahu',
    arabicHeader: 'صَلَوَاتُ النَّبِيِّ',
    arabicLines: [
      'اِرْحَمْنَا يَآ اَرْحَمَ الرَّاحِمِيْنَ ۞ اِرْحَمْنَا يَآ اَرْحَمَ الرَّاحِمِيْنَ',
      'اِنَّ اللّٰهَ وَمَلٰۤىِٕكَتَهٗ يُصَلُّوْنَ عَلَى النَّبِيِّ ۗ يٰٓاَيُّهَا الَّذِيْنَ اٰمَنُوْا صَلُّوْا عَلَيْهِ',
      'وَسَلِّمُوْا تَسْلِيْمًا',
    ],
    transliteration: "Ya Arhamar Rahimin · Innallaha wa malaikatahu yushalluna 'alan Nabi",
    notes: 'Penutup ayat-ayat Al-Baqarah dan pengantar sholawat atas Nabi ﷺ',
  },
  {
    page: 14,
    title: 'Sholawat Afdhala Sholatin',
    chapter: 'Tahlil',
    subtitle: 'Habibillah · Syamsidh Dhuha · Badrid Duja',
    arabicHeader: 'اَفْضَلُ الصَّلَوَاتِ',
    arabicLines: [
      'اَللّٰهُمَّ صَلِّ اَفْضَلَ صَلَاةٍ عَلٰى اَسْعَدِ مَخْلُوْقَاتِكَ نُوْرِ الْهُدٰى',
      'سَيِّدِنَا وَمَوْلَانَا مُحَمَّدٍ وَّعَلٰى اٰلِ سَيِّدِنَا مُحَمَّدٍ',
      'حَبِيْبِ اللّٰهِ ۞ شَمْسِ الضُّحٰى ۞ بَدْرِ الدُّجٰى',
    ],
    transliteration: "Allahumma shalli afdhala sholatin 'ala as'adi makhluqatika nuril huda",
    notes: 'Sholawat Afdhala Sholatin · Habibillah · Syamsidh Dhuha · Badrid Duja',
  },
  {
    page: 15,
    title: 'Istighfar, Dzikir Tahlil 100x & Fatihah',
    chapter: 'Tahlil',
    subtitle: 'La Ilaha Illallah (100 Kali)',
    arabicHeader: 'اَلْاِسْتِغْفَارُ وَالذِّكْرُ',
    arabicLines: [
      'اَسْتَغْفِرُ اللّٰهَ الْعَظِيْمَ (٣×)',
      'اَفْضَلُ الذِّكْرِ فَاعْلَمْ اَنَّهٗ لَآ اِلٰهَ اِلَّا اللّٰهُ',
      'لَآ اِلٰهَ اِلَّا اللّٰهُ (١٠٠×) ۞ مُحَمَّدٌ رَّسُوْلُ اللّٰهِ ﷺ',
    ],
    transliteration: "Astaghfirullahal 'azhim · La ilaha illallah (100 kali)",
    notes: 'Dzikir tahlil seratus kali dilanjutkan doa tahlil dan Al-Fatihah',
  },
  {
    page: 16,
    title: 'Sholawat Nariyah & Maulid',
    chapter: 'Sholawat Nariyah',
    subtitle: 'Allahumma Shalli Sholatan Kamilatan',
    arabicHeader: 'صَلَوَاتُ النَّارِيَّةِ',
    arabicLines: [
      'اَللّٰهُمَّ صَلِّ صَلَاةً كَامِلَةً وَسَلِّمْ سَلَامًا تَامًّا عَلٰى سَيِّدِنَا مُحَمَّدٍ',
      'الَّذِيْ تَنْحَلُّ بِهِ الْعُقَدُ وَتَنْفَرِجُ بِهِ الْكُرَبُ وَتُقْضٰى بِهِ الْحَوَاۤئِجُ',
      'وَتُنَالُ بِهِ الرَّغَاۤئِبُ وَحُسْنُ الْخَوَاتِمِ وَيُسْتَسْقَى الْغَمَامُ بِوَجْهِهِ الْكَرِيْمِ',
    ],
    transliteration: "Allahumma shalli sholatan kamilatan wa sallim salaman tamman 'ala Sayyidina Muhammad",
    notes: "Sholawat Nariyah & pembuka bacaan Maulid Diba'/Simtudduror",
  },
  {
    page: 17,
    title: 'Mahallul Qiyam (Bagian 1)',
    chapter: 'Mahallul Qiyam',
    subtitle: "Ya Nabi Salam 'Alaika · Asyraqal Kaunu",
    arabicHeader: 'مَحَلُّ الْقِيَامِ (١)',
    arabicLines: [
      'يَا نَبِيْ سَلَامٌ عَلَيْكَ ۞ يَا رَسُوْلُ سَلَامٌ عَلَيْكَ',
      'يَا حَبِيْبُ سَلَامٌ عَلَيْكَ ۞ صَلَوَاتُ اللّٰهِ عَلَيْكَ',
      'اَشْرَقَ الْكَوْنُ ابْتِهَاجًا ۞ بِوُجُوْدِ الْمُصْطَفٰى اَحْمَدْ',
    ],
    transliteration: "Ya Nabi salam 'alaika · Ya Rasul salam 'alaika · Asyraqal kaunubtihaja",
    notes: 'Mahallul Qiyam Bagian 1 · Jamaah berdiri penuh takdzim dan cinta',
  },
  {
    page: 18,
    title: 'Mahallul Qiyam (Bagian 2)',
    chapter: 'Mahallul Qiyam',
    subtitle: "Marhaban Ya Nurul 'Aini · Marhaban Jaddal Husaini",
    arabicHeader: 'مَحَلُّ الْقِيَامِ (٢)',
    arabicLines: [
      'مَرْحَبًا يَا نُوْرَ الْعَيْنِ ۞ مَرْحَبًا جَدَّ الْحُسَيْنِ',
      'مَرْحَبًا يَا مَرْحَبًا ۞ يَا رَسُوْلَ اللّٰهِ اَهْلًا',
      'بِكَ اِنَّا بِكَ نَسْعَدْ ۞ وَبِجَاهِكَ يَا اِلٰهِيْ',
    ],
    transliteration: "Marhaban ya nurul 'aini · Marhaban jaddal Husaini",
    notes: 'Mahallul Qiyam Bagian 2 · Lantunan marhaban menyambut kelahiran Nabi ﷺ',
  },
  {
    page: 19,
    title: "Mahallul Qiyam & Thola'al Badru",
    chapter: 'Mahallul Qiyam',
    subtitle: "Rabbi Faghfirli Dzunubi · Thola'al Badru 'Alaina",
    arabicHeader: 'طَلَعَ الْبَدْرُ عَلَيْنَا',
    arabicLines: [
      'رَبِّ فَاغْفِرْ لِيْ ذُنُوْبِيْ ۞ بِبَرْكَةِ الْهَادِيْ مُحَمَّدْ',
      'طَلَعَ الْبَدْرُ عَلَيْنَا ۞ مِنْ ثَنِيَّاتِ الْوَدَاعِ',
      'وَجَبَ الشُّكْرُ عَلَيْنَا ۞ مَا دَعَا لِلّٰهِ دَاعٍ',
    ],
    transliteration: "Rabbi faghfirli dzunubi · Thola'al badru 'alaina min tsaniyyatil wada'",
    notes: "Penutup Mahallul Qiyam & Qosidah Thola'al Badru 'Alaina",
  },
  {
    page: 20,
    title: "Doa Ummat & Qosidah 'Ibadallah",
    chapter: 'Mahallul Qiyam',
    subtitle: "'Ibadallah Rijalallah · Penutup",
    arabicHeader: 'قَصِيْدَةُ عِبَادَ اللّٰهِ',
    arabicLines: [
      'عِبَادَ اللّٰهِ رِجَالَ اللّٰهِ ۞ اَغِيْثُوْنَا لِاَجْلِ اللّٰهِ',
      'وَكُوْنُوْا عَوْنَنَا لِلّٰهِ ۞ عَسٰى نَحْظٰى بِفَضْلِ اللّٰهِ',
      'اَللّٰهُمَّ اغْفِرْ لِلْمُؤْمِنِيْنَ وَالْمُؤْمِنَاتِ ۞ اٰمِيْنَ يَا رَبَّ الْعَالَمِيْنَ',
    ],
    transliteration: "'Ibadallah rijalallah aghitsuna li-ajlillah · Doa Ummat & Penutup",
    notes: 'Penutup Rutinan Malam Minggu · Karya Pondok Mandiri & Karya Santri Mandiri',
  },
];

export interface QuickChapterLink {
  label: string;
  page: number;
}

export const QUICK_CHAPTERS: QuickChapterLink[] = [
  { label: 'Sampul', page: 1 },
  { label: 'Yasin', page: 2 },
  { label: 'Tahlil', page: 10 },
  { label: 'Nariyah', page: 16 },
  { label: 'Mahallul Qiyam', page: 17 },
];

export function getChapterTheme(chapter: string): ChapterTheme {
  switch (chapter) {
    case 'Surah Yasin':
      return {
        bgImage: '/images/img_bg_yasin.jpg',
        primaryColor: '#1E509A',
        goldColor: '#C2963E',
        softTint: 'rgba(30, 80, 154, 0.08)',
      };
    case 'Tahlil':
      return {
        bgImage: '/images/img_bg_tahlil.jpg',
        primaryColor: '#115E46',
        goldColor: '#C2963E',
        softTint: 'rgba(17, 94, 70, 0.08)',
      };
    case 'Sholawat Nariyah':
      return {
        bgImage: '/images/img_bg_nariyah.jpg',
        primaryColor: '#1E3A8A',
        goldColor: '#D97706',
        softTint: 'rgba(30, 58, 138, 0.08)',
      };
    default:
      return {
        bgImage: '/images/img_bg_qiyam.jpg',
        primaryColor: '#0F5C6E',
        goldColor: '#B45309',
        softTint: 'rgba(15, 92, 110, 0.08)',
      };
  }
}
