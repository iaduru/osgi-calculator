package dev.iaduru.calculator;

import dev.iaduru.converter.NumberConverterService;
import dev.iaduru.ui.CalculatorFrame;

import javax.swing.*;
import java.util.Locale;
import java.util.logging.Logger;

public class CalculatorServiceImpl implements CalculatorService {

    private static final Logger log = Logger.getLogger(CalculatorServiceImpl.class.getName());

    private final NumberConverterService converterService;

    public CalculatorServiceImpl(NumberConverterService converterService) {
        this.converterService = converterService;
    }

    @Override
    public long calculate(long number1, long number2, Operation operation) {
        long result = switch (operation) {
            case ADD      -> number1 + number2;
            case SUBTRACT -> number1 - number2;
            case MULTIPLY -> number1 * number2;
            case DIVIDE   -> {
                if (number2 == 0){
                    throw new ArithmeticException("Division by zero");
                }
                yield number1 / number2;
            }
        };
        log.info(() -> operation + "(" + number1 + ", " + number2 + ") = " + result);
        return result;
    }

    @Override
    public void showUI(Locale locale) {
        SwingUtilities.invokeLater(() -> new CalculatorFrame(this, converterService, locale).setVisible(true));
    }
   
}