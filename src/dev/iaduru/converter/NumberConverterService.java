package dev.iaduru.converter;

import java.util.Locale;

public interface NumberConverterService {
    String numberToWords(long number, Locale locale);
    long wordsToNumber(String words, Locale locale);
}