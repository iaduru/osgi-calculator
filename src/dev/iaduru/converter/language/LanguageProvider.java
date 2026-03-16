package dev.iaduru.converter.language;

import java.util.Locale;

public interface LanguageProvider {
    boolean supports(Locale locale);
    String numberToWords(long number);
    long wordsToNumber(String words);
}