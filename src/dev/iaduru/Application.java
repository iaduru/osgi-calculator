package dev.iaduru;

import dev.iaduru.calculator.CalculatorService;
import dev.iaduru.calculator.CalculatorServiceImpl;
import dev.iaduru.converter.NumberConverterService;
import dev.iaduru.converter.NumberConverterServiceImpl;

import java.util.Locale;

public class Application {

    public static void main(String[] args) {
        Locale locale = "en".equals(Locale.getDefault().getLanguage()) ? Locale.ENGLISH : new Locale("tr", "TR");
        NumberConverterService converterService = new NumberConverterServiceImpl();
        CalculatorService calculatorService = new CalculatorServiceImpl(converterService);
        calculatorService.showUI(locale);
    }
}