package com.calculator.converter.language;

import org.junit.jupiter.api.*;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EnglishLanguageProvider Tests")
class EnglishLanguageProviderTest {

    private final EnglishLanguageProvider provider = new EnglishLanguageProvider();

    @Test void supportsEnglish() {
        assertTrue(provider.supports(Locale.ENGLISH));
    }
    @Test void doesNotSupportTurkish() {
        assertFalse(provider.supports(Locale.of("tr")));
    }

    @Nested @DisplayName("numberToWords")
    class NumberToWords {

        @Test void zero() {
            assertEquals("zero", provider.numberToWords(0));
        }
        @Test void one() {
            assertEquals("one", provider.numberToWords(1));
        }
        @Test void fifteen() {
            assertEquals("fifteen", provider.numberToWords(15));
        }
        @Test void twentySix() {
            assertEquals("twenty six", provider.numberToWords(26));
        }
        @Test void hundred() {
            assertEquals("one hundred", provider.numberToWords(100));
        }
        @Test void thousand() {
            assertEquals("one thousand", provider.numberToWords(1000));
        }
        @Test void complex() {
            assertEquals("two thousand three hundred forty five", provider.numberToWords(2345));
        }
        @Test void negative() {
            assertEquals("negative five", provider.numberToWords(-5));
        }
        @Test void noOverflow() {
            assertDoesNotThrow(() -> provider.numberToWords(1_000_000_057L * 3_000_084L));
        }
    }

    @Nested @DisplayName("wordsToNumber")
    class WordsToNumber {

        @Test void zero() {
            assertEquals(0, provider.wordsToNumber("zero"));
        }
        @Test void fifteen() {
            assertEquals(15, provider.wordsToNumber("fifteen"));
        }
        @Test void hundred() {
            assertEquals(100, provider.wordsToNumber("one hundred"));
        }
        @Test void thousand() {
            assertEquals(1000, provider.wordsToNumber("one thousand"));
        }
        @Test void complex() {
            assertEquals(2345, provider.wordsToNumber("two thousand three hundred forty five"));
        }
        @Test void empty() {
            assertThrows(IllegalArgumentException.class, () -> provider.wordsToNumber(""));
        }
        @Test void unknown() {
            assertThrows(IllegalArgumentException.class, () -> provider.wordsToNumber("invalid"));
        }
    }

}