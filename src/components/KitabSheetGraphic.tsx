import { BOOK_SECTIONS, getChapterTheme } from '../data/bookSections';

interface KitabSheetGraphicProps {
  pageNum: number;
  darkPaperTint?: boolean;
  compact?: boolean;
}

export function KitabSheetGraphic({
  pageNum,
  darkPaperTint = false,
  compact = false,
}: KitabSheetGraphicProps) {
  const meta = BOOK_SECTIONS[pageNum - 1] ?? BOOK_SECTIONS[0];

  if (pageNum === 1) {
    return (
      <img
        src="/images/sampul_ksm.jpg"
        alt={`${meta.title} (Lembar 1)`}
        draggable={false}
        className={`w-full h-full object-cover select-none transition-[filter] duration-200 ${
          darkPaperTint ? 'brightness-[0.90] sepia-[0.14] contrast-[1.03]' : ''
        }`}
      />
    );
  }

  const theme = getChapterTheme(meta.chapter);

  if (compact) {
    return (
      <div
        className="relative w-full h-full overflow-hidden flex items-center justify-center bg-[#FDFBF7]"
        style={{
          backgroundImage: `url(${theme.bgImage})`,
          backgroundSize: 'cover',
          backgroundPosition: 'center',
        }}
      >
        <div className="w-[62%] h-[62%] rounded-[2px] bg-[#FDFBF7]/92 flex flex-col items-center justify-center px-1 text-center">
          <span
            className="font-mono-num text-[9px] font-semibold"
            style={{ color: theme.primaryColor }}
          >
            {String(meta.page).padStart(2, '0')}
          </span>
          <span className="font-arabic text-[8px] leading-tight text-[#1C1917] line-clamp-2 mt-0.5">
            {meta.arabicHeader}
          </span>
        </div>
      </div>
    );
  }

  return (
    <div
      className={`relative w-full h-full overflow-hidden bg-[#FDFBF7] select-none transition-[filter] duration-200 ${
        darkPaperTint ? 'brightness-[0.90] sepia-[0.14] contrast-[1.03]' : ''
      }`}
    >
      <img
        src={theme.bgImage}
        alt=""
        aria-hidden="true"
        draggable={false}
        className="absolute inset-0 w-full h-full object-cover pointer-events-none"
      />

      {/* Safe luminous parchment reading center inside illuminated arch */}
      <div className="relative z-10 w-full h-full flex items-center justify-center px-[21%] pt-[24%] pb-[16%]">
        <div className="w-full h-full rounded-xl bg-[#FDFBF7]/92 backdrop-blur-[1px] px-3 sm:px-5 py-3 sm:py-4 flex flex-col items-center justify-between text-center shadow-[0_2px_10px_rgba(28,25,23,0.05)]">
          {/* Chapter & Sheet Pill */}
          <div className="flex flex-col items-center gap-1.5">
            <span
              className="inline-flex items-center px-2.5 py-0.5 rounded-full text-[9px] sm:text-[10px] font-mono-num font-semibold tracking-wider text-white border"
              style={{
                backgroundColor: theme.primaryColor,
                borderColor: theme.goldColor,
              }}
            >
              {meta.chapter.toUpperCase()} · LEMBAR {String(meta.page).padStart(2, '0')}
            </span>

            <h2 className="font-display text-sm sm:text-lg md:text-xl font-bold text-[#1C1917] leading-tight line-clamp-1">
              {meta.title}
            </h2>
            <p
              className="text-[9px] sm:text-[11px] font-semibold leading-tight line-clamp-1"
              style={{ color: theme.primaryColor }}
            >
              {meta.subtitle}
            </p>
          </div>

          {/* Illuminated Arabic Header Cartouche */}
          <div
            className="w-full rounded-lg px-2.5 py-1.5 sm:py-2 border"
            style={{
              backgroundColor: theme.softTint,
              borderColor: theme.goldColor,
            }}
          >
            <p
              dir="rtl"
              className="font-arabic text-base sm:text-xl font-bold leading-snug"
              style={{ color: theme.primaryColor }}
            >
              {meta.arabicHeader}
            </p>
          </div>

          {/* Arabic Verses */}
          <div className="w-full flex-1 flex flex-col items-center justify-center gap-1.5 sm:gap-2.5 my-1 overflow-hidden">
            {meta.arabicLines.map((line, idx) => (
              <div key={idx} className="w-full flex flex-col items-center">
                <p
                  dir="rtl"
                  className="font-arabic text-sm sm:text-lg md:text-[19px] text-[#1C1917] leading-relaxed"
                >
                  {line}
                </p>
                {idx < meta.arabicLines.length - 1 && (
                  <div className="flex items-center justify-center gap-2 mt-1 w-28">
                    <span className="h-[1px] flex-1" style={{ backgroundColor: theme.goldColor }} />
                    <span
                      className="w-1.5 h-1.5 rotate-45 inline-block"
                      style={{ backgroundColor: theme.goldColor }}
                    />
                    <span className="h-[1px] flex-1" style={{ backgroundColor: theme.goldColor }} />
                  </div>
                )}
              </div>
            ))}
          </div>

          {/* Transliteration & Devotional Guide Card */}
          <div className="w-full flex flex-col items-center gap-1.5">
            <div
              className="w-full rounded-lg px-2.5 py-1.5 border text-center"
              style={{
                backgroundColor: theme.softTint,
                borderColor: theme.goldColor,
              }}
            >
              <p className="text-[9px] sm:text-[10.5px] italic text-[#44403C] line-clamp-2 leading-snug">
                {meta.transliteration}
              </p>
              <p className="text-[8.5px] sm:text-[10px] text-[#645E58] line-clamp-1 mt-0.5">
                {meta.notes}
              </p>
            </div>

            <span
              className="inline-flex items-center justify-center px-2.5 py-0.5 rounded-full text-[9px] font-mono-num font-semibold text-white border"
              style={{
                backgroundColor: theme.primaryColor,
                borderColor: theme.goldColor,
              }}
            >
              {String(meta.page).padStart(2, '0')}
            </span>
          </div>
        </div>
      </div>
    </div>
  );
}
