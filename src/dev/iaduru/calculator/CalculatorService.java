package dev.iaduru.calculator;

import java.util.Locale;

public interface CalculatorService {
    long calculate(long number1, long number2, Operation operation);
    void showUI(Locale locale);
}