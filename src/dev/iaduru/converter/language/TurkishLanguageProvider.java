package dev.iaduru.converter.language;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class TurkishLanguageProvider extends AbstractLanguageProvider {

    private static final String[] BIRLER = {"", "bir", "iki", "üç", "dört", "beş", "altı", "yedi", "sekiz", "dokuz"};
    private static final String[] ONLAR = {"", "on", "yirmi", "otuz", "kırk", "elli", "altmış", "yetmiş", "seksen", "doksan"};
    private static final String[] BUYUK_BIRIM = {"", "bin", "milyon", "milyar", "trilyon", "katrilyon", "kentilyon"};

    private static final Map<String, Long> WORD_MAP = new HashMap<>();
    static {
        WORD_MAP.put("sıfır",     0L);
        WORD_MAP.put("bir",       1L);
        WORD_MAP.put("iki",       2L);
        WORD_MAP.put("üç",        3L);
        WORD_MAP.put("dört",      4L);
        WORD_MAP.put("beş",       5L);
        WORD_MAP.put("altı",      6L);
        WORD_MAP.put("yedi",      7L);
        WORD_MAP.put("sekiz",     8L);
        WORD_MAP.put("dokuz",     9L);
        WORD_MAP.put("on",        10L);
        WORD_MAP.put("yirmi",     20L);
        WORD_MAP.put("otuz",      30L);
        WORD_MAP.put("kırk",      40L);
        WORD_MAP.put("elli",      50L);
        WORD_MAP.put("altmış",    60L);
        WORD_MAP.put("yetmiş",    70L);
        WORD_MAP.put("seksen",    80L);
        WORD_MAP.put("doksan",    90L);
        WORD_MAP.put("yüz",       100L);
        WORD_MAP.put("bin",       1_000L);
        WORD_MAP.put("milyon",    1_000_000L);
        WORD_MAP.put("milyar",    1_000_000_000L);
        WORD_MAP.put("trilyon",   1_000_000_000_000L);
        WORD_MAP.put("katrilyon", 1_000_000_000_000_000L);
        WORD_MAP.put("kentilyon", 1_000_000_000_000_000_000L);
    }

    @Override
    public boolean supports(Locale locale) {
        return "tr".equals(locale.getLanguage());
    }

    @Override
    public String numberToWords(long number) {
        if (number == 0) {
            return "sıfır";
        }
        if (number < 0) {
            return "eksi " + numberToWords(-number);
        }
        return convert(number).trim();
    }

    @Override
    public long wordsToNumber(String words) {
        return parseTokens(words, WORD_MAP, "bin", "yüz");
    }

    private String convert(long number) {
        String[] groups = new String[BUYUK_BIRIM.length];
        long remaining = number;
        int count = 0;
        int groupIndex = 0;

        while (remaining > 0) {
            int group = (int) (remaining % 1000);
            if (group != 0) {
                String text = convertHundreds(group);
                groups[count++] = buildGroupText(group, groupIndex, text);
            }
            remaining /= 1000;
            groupIndex++;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = count - 1; i >= 0; i--)
            sb.append(groups[i]).append(" ");
        return sb.toString();
    }

    private String buildGroupText(int group, int groupIndex, String text) {
        if (groupIndex == 1 && group == 1) {
            return "bin";
        }

        String birim = BUYUK_BIRIM[groupIndex];
        return birim.isEmpty() ? text : text + " " + birim;
    }

    private String convertHundreds(int n) {
        StringBuilder sb = new StringBuilder();
        int yuzler = n / 100;
        int kalan = n % 100;

        if (yuzler == 1) {
            sb.append("yüz ");
        }
        else if (yuzler > 1)  {
            sb.append(BIRLER[yuzler]).append(" yüz ");
        }

        if (kalan / 10 > 0) {
            sb.append(ONLAR[kalan / 10]).append(" ");
        }
        if (kalan % 10 > 0) {
            sb.append(BIRLER[kalan % 10]).append(" ");
        }
        return sb.toString().trim();
    }
}