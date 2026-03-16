package com.calculator;

import com.calculator.calculator.CalculatorServiceImpl;
import com.calculator.calculator.CalculatorService;
import com.calculator.calculator.Operation;
import com.calculator.converter.NumberConverterService;
import com.calculator.converter.NumberConverterServiceImpl;
import org.junit.jupiter.api.*;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CalculatorService Tests")
class CalculatorTest {

    private static NumberConverterService converterService;
    private static CalculatorService calculatorService;

    private static final Locale TR = Locale.of("tr", "TR");
    private static final Locale EN = Locale.ENGLISH;

    @BeforeAll
    static void setup() {
        converterService  = new NumberConverterServiceImpl();
        calculatorService = new CalculatorServiceImpl(converterService);
    }

    @Nested
    @DisplayName("Arithmetic")
    class Arithmetic {

        @Test void add() {
            assertEquals(15, calculatorService.calculate(10, 5, Operation.ADD));
        }
        @Test void addNegative() {
            assertEquals(0, calculatorService.calculate(-5, 5, Operation.ADD));
        }
        @Test void subtract() {
            assertEquals(5, calculatorService.calculate(10, 5, Operation.SUBTRACT));
        }
        @Test void multiply() {
            assertEquals(50, calculatorService.calculate(10, 5, Operation.MULTIPLY));
        }
        @Test void divide() {
            assertEquals(2, calculatorService.calculate(10, 5, Operation.DIVIDE));
        }
        @Test void divideInteger() {
            assertEquals(3, calculatorService.calculate(10, 3, Operation.DIVIDE));
        }
        @Test void divideByZero() {
            assertThrows(ArithmeticException.class, () -> calculatorService.calculate(10, 0, Operation.DIVIDE));
        }
    }

    @Nested
    @DisplayName("Locale fallback")
    class LocaleFallback {

        @Test
        @DisplayName("Unknown locale falls back to Turkish")
        void unknownLocale() {
            String result = converterService.numberToWords(1, Locale.GERMAN);
            assertEquals("bir", result);
        }
    }

    @Nested
    @DisplayName("Large number operations")
    class LargeNumbers {

        @Test
        @DisplayName("billion × million (no overflow)")
        void noOverflow() {
            long result = calculatorService.calculate(1_000_000_057L, 3_000_084L, Operation.MULTIPLY);
            assertDoesNotThrow(() -> converterService.numberToWords(result, EN));
            assertDoesNotThrow(() -> converterService.numberToWords(result, TR));
        }
    }
}