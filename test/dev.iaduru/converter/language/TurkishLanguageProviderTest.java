package com.calculator.converter.language;

import org.junit.jupiter.api.*;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TurkishLanguageProvider Tests")
class TurkishLanguageProviderTest {

    private final TurkishLanguageProvider provider = new TurkishLanguageProvider();

    @Test void supportsTurkish() { assertTrue(provider.supports(Locale.of("tr", "TR"))); }
    @Test void doesNotSupportEn() { assertFalse(provider.supports(Locale.ENGLISH)); }

    @Nested @DisplayName("numberToWords")
    class NumberToWords {

        @Test void zero() {
            assertEquals("sıfır", provider.numberToWords(0));
        }
        @Test void one() {
            assertEquals("bir", provider.numberToWords(1));
        }
        @Test void fifteen() {
            assertEquals("on beş", provider.numberToWords(15));
        }
        @Test void hundred() {
            assertEquals("yüz", provider.numberToWords(100));
        }
        @Test void thousand() {
            assertEquals("bin", provider.numberToWords(1000));
        }
        @Test void twoThousand() {
            assertEquals("iki bin", provider.numberToWords(2000));
        }
        @Test void complex() {
            assertEquals("iki bin üç yüz kırk beş", provider.numberToWords(2345));
        }
        @Test void negative() {
            assertEquals("eksi beş", provider.numberToWords(-5));
        }
        @Test void noOverflow() {
            assertDoesNotThrow(() -> provider.numberToWords(1_000_000_057L * 3_000_084L));
        }
    }

    @Nested @DisplayName("wordsToNumber")
    class WordsToNumber {

        @Test void zero() {
            assertEquals(0, provider.wordsToNumber("sıfır"));
        }
        @Test void fifteen() {
            assertEquals(15, provider.wordsToNumber("on beş"));
        }
        @Test void hundred() {
            assertEquals(100, provider.wordsToNumber("yüz"));
        }
        @Test void thousand(){
            assertEquals(1000, provider.wordsToNumber("bin"));
        }
        @Test void complex() {
            assertEquals(2345, provider.wordsToNumber("iki bin üç yüz kırk beş"));
        }
        @Test void empty() {
            assertThrows(IllegalArgumentException.class, () -> provider.wordsToNumber(""));
        }
        @Test void unknown() {
            assertThrows(IllegalArgumentException.class, () -> provider.wordsToNumber("geçersiz"));
        }
    }

}