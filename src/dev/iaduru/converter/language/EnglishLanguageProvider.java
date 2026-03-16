package dev.iaduru.converter.language;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class EnglishLanguageProvider extends AbstractLanguageProvider {

    private static final String[] ONES = {
        "", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten",
            "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen"
    };
    private static final String[] TENS = { "", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety"};
    private static final String[] LARGE_UNITS = {"", "thousand", "million", "billion", "trillion", "quadrillion", "quintillion"};

    private static final Map<String, Long> WORD_MAP = new HashMap<>();
    static {
        WORD_MAP.put("zero",         0L);
        WORD_MAP.put("one",          1L);
        WORD_MAP.put("two",          2L);
        WORD_MAP.put("three",        3L);
        WORD_MAP.put("four",         4L);
        WORD_MAP.put("five",         5L);
        WORD_MAP.put("six",          6L);
        WORD_MAP.put("seven",        7L);
        WORD_MAP.put("eight",        8L);
        WORD_MAP.put("nine",         9L);
        WORD_MAP.put("ten",          10L);
        WORD_MAP.put("eleven",       11L);
        WORD_MAP.put("twelve",       12L);
        WORD_MAP.put("thirteen",     13L);
        WORD_MAP.put("fourteen",     14L);
        WORD_MAP.put("fifteen",      15L);
        WORD_MAP.put("sixteen",      16L);
        WORD_MAP.put("seventeen",    17L);
        WORD_MAP.put("eighteen",     18L);
        WORD_MAP.put("nineteen",     19L);
        WORD_MAP.put("twenty",       20L);
        WORD_MAP.put("thirty",       30L);
        WORD_MAP.put("forty",        40L);
        WORD_MAP.put("fifty",        50L);
        WORD_MAP.put("sixty",        60L);
        WORD_MAP.put("seventy",      70L);
        WORD_MAP.put("eighty",       80L);
        WORD_MAP.put("ninety",       90L);
        WORD_MAP.put("hundred",      100L);
        WORD_MAP.put("thousand",     1_000L);
        WORD_MAP.put("million",      1_000_000L);
        WORD_MAP.put("billion",      1_000_000_000L);
        WORD_MAP.put("trillion",     1_000_000_000_000L);
        WORD_MAP.put("quadrillion",  1_000_000_000_000_000L);
        WORD_MAP.put("quintillion",  1_000_000_000_000_000_000L);
    }

    @Override
    public boolean supports(Locale locale) {
        return "en".equals(locale.getLanguage());
    }

    @Override
    public String numberToWords(long number) {
        if (number == 0) {
            return "zero";
        }
        if (number < 0) {
            return "negative " + numberToWords(-number);
        }
        return convert(number).trim();
    }

    @Override
    public long wordsToNumber(String words) {
        return parseTokens(words, WORD_MAP, "thousand", "hundred");
    }

    private String convert(long number) {

        String[] groups = new String[LARGE_UNITS.length];
        long remaining = number;
        int count = 0;
        int groupIndex = 0;

        while (remaining > 0) {
            int group = (int) (remaining % 1000);
            if (group != 0) {
                String text = convertHundreds(group);
                groups[count++] = LARGE_UNITS[groupIndex].isEmpty() ? text : text + " " + LARGE_UNITS[groupIndex];
            }
            remaining /= 1000;
            groupIndex++;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = count - 1; i >= 0; i--) {
            sb.append(groups[i]);
            if (i > 0) {
                sb.append(" ");
            }
        }
        return sb.toString();
    }

    private String convertHundreds(int n) {
        StringBuilder sb = new StringBuilder();
        int hundreds = n / 100;
        int remainder = n % 100;

        if (hundreds > 0) {
            sb.append(ONES[hundreds]).append(" hundred");
            if (remainder > 0) {
                sb.append(" ");
            }
        }

        if (remainder > 0) {
            if (remainder < 20) {
                sb.append(ONES[remainder]);
            } else {
                sb.append(TENS[remainder / 10]);
                if (remainder % 10 > 0) {
                    sb.append(" ").append(ONES[remainder % 10]);
                }
            }
        }
        return sb.toString();
    }
}