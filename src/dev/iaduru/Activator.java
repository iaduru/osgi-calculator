package dev.iaduru;

import dev.iaduru.calculator.CalculatorService;
import dev.iaduru.calculator.CalculatorServiceImpl;
import dev.iaduru.converter.NumberConverterService;
import dev.iaduru.converter.NumberConverterServiceImpl;
import org.osgi.framework.BundleActivator;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;

import java.util.Locale;

public class Activator implements BundleActivator {

    private ServiceRegistration<NumberConverterService> converterReg;
    private ServiceRegistration<CalculatorService> calculatorReg;

    @Override
    public void start(BundleContext context) {
        NumberConverterService converterService = new NumberConverterServiceImpl();
        converterReg = context.registerService(NumberConverterService.class, converterService, null);

        CalculatorService calculatorService = new CalculatorServiceImpl(converterService);
        calculatorReg = context.registerService(CalculatorService.class, calculatorService, null);

        Locale locale = "en".equals(Locale.getDefault().getLanguage()) ? Locale.ENGLISH : Locale.of("tr", "TR");
        calculatorService.showUI(locale);
    }

    @Override
    public void stop(BundleContext context) {
        if (calculatorReg  != null) calculatorReg.unregister();
        if (converterReg   != null) converterReg.unregister();
    }
}
