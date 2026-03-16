package dev.iaduru.converter;

import dev.iaduru.converter.language.EnglishLanguageProvider;
import dev.iaduru.converter.language.LanguageProvider;
import dev.iaduru.converter.language.TurkishLanguageProvider;

import java.util.List;
import java.util.Locale;

public class NumberConverterServiceImpl implements NumberConverterService {

    private final List<LanguageProvider> providers = List.of(new TurkishLanguageProvider(), new EnglishLanguageProvider());

    @Override
    public String numberToWords(long number, Locale locale) {
        return resolve(locale).numberToWords(number);
    }

    @Override
    public long wordsToNumber(String words, Locale locale) {
        return resolve(locale).wordsToNumber(words);
    }

    private LanguageProvider resolve(Locale locale) {
        return providers.stream().filter(p -> p.supports(locale))
                .findFirst()
                .orElse(providers.getFirst());
    }
}