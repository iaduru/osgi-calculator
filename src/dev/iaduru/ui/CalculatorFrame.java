package dev.iaduru.ui;

import dev.iaduru.calculator.CalculatorService;
import dev.iaduru.calculator.Operation;
import dev.iaduru.converter.NumberConverterService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;

public class CalculatorFrame extends JFrame {

    private static final Logger log = Logger.getLogger(CalculatorFrame.class.getName());

    private static final Map<String, Map<LabelKey, String>> LABELS = Map.of(
            "Türkçe", Map.of(
                    LabelKey.TITLE, "Hesap Makinesi",
                    LabelKey.LBL_LANGUAGE, "Dil:",
                    LabelKey.LBL_NUMBER1, "Birinci Sayı:",
                    LabelKey.LBL_NUMBER2, "İkinci Sayı:",
                    LabelKey.LBL_RESULT, "Sonuç:",
                    LabelKey.ERR_TITLE, "Hata",
                    LabelKey.ERR_EMPTY, "Alan boş bırakılamaz",
                    LabelKey.ERR_DIVISION, "Sıfıra bölme hatası",
                    LabelKey.ERR_UNKNOWN, "Bilinmeyen kelime: "
            ),
            "English", Map.of(
                    LabelKey.TITLE, "Calculator",
                    LabelKey.LBL_LANGUAGE, "Language:",
                    LabelKey.LBL_NUMBER1, "First Number:",
                    LabelKey.LBL_NUMBER2, "Second Number:",
                    LabelKey.LBL_RESULT, "Result:",
                    LabelKey.ERR_TITLE, "Error",
                    LabelKey.ERR_EMPTY, "Input cannot be empty",
                    LabelKey.ERR_DIVISION, "Division by zero",
                    LabelKey.ERR_UNKNOWN, "Unrecognized word: "
            )
    );

    private static final Map<String, Locale> LOCALES = Map.of(
        "Türkçe", Locale.of("tr", "TR"),
        "English", Locale.ENGLISH
    );

    private final CalculatorService calculatorService;
    private final NumberConverterService converterService;

    private final JTextField number1Field = new JTextField(20);
    private final JTextField number2Field = new JTextField(20);
    private final JTextArea resultArea = new JTextArea(4, 20);
    private final JComboBox<String> languageSelector = new JComboBox<>(LABELS.keySet().toArray(new String[0]));

    private final JLabel number1Label = new JLabel();
    private final JLabel number2Label = new JLabel();
    private final JLabel resultLabel = new JLabel();
    private final JLabel languageLabel = new JLabel();

    public CalculatorFrame(CalculatorService calculatorService, NumberConverterService converterService, Locale defaultLocale) {

        this.calculatorService = calculatorService;
        this.converterService  = converterService;

        String defaultLanguage = LOCALES.entrySet().stream()
                .filter(e -> e.getValue().getLanguage().equals(defaultLocale.getLanguage()))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse("Türkçe");
        languageSelector.setSelectedItem(defaultLanguage);

        initUI();
    }

    private void initUI() {

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setEditable(false);
        resultArea.setFont(number1Field.getFont());
        resultArea.setBackground(UIManager.getColor("TextField.background"));
        resultArea.setBorder(UIManager.getBorder("TextField.border"));

        JScrollPane resultScroll = new JScrollPane(resultArea, JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        resultScroll.setBorder(null);

        JPanel main = new JPanel(new GridBagLayout());
        main.setBorder(new EmptyBorder(12, 16, 12, 16));

        GridBagConstraints labelConst = new GridBagConstraints();
        labelConst.anchor = GridBagConstraints.WEST;
        labelConst.insets = new Insets(7, 0, 5, 10);
        labelConst.gridx = 0;
        labelConst.weightx = 0;

        GridBagConstraints fieldConst = new GridBagConstraints();
        fieldConst.fill = GridBagConstraints.HORIZONTAL;
        fieldConst.weightx = 1.0;
        fieldConst.insets = new Insets(5, 0, 5, 0);
        fieldConst.gridx = 1;
        fieldConst.gridwidth = GridBagConstraints.REMAINDER;

        labelConst.gridy = 0;
        fieldConst.gridy = 0;
        main.add(languageLabel, labelConst);
        languageSelector.addActionListener(e -> whenLanguageChanged());
        main.add(languageSelector, fieldConst);

        labelConst.gridy = 1;
        fieldConst.gridy = 1;
        main.add(number1Label, labelConst);
        main.add(number1Field, fieldConst);

        labelConst.gridy = 2;
        fieldConst.gridy = 2;
        main.add(number2Label, labelConst);
        main.add(number2Field, fieldConst);

        JPanel btnPanel = new JPanel(new GridLayout(1, 4, 6, 0));
        btnPanel.add(makeButton("+", Operation.ADD));
        btnPanel.add(makeButton("-", Operation.SUBTRACT));
        btnPanel.add(makeButton("x", Operation.MULTIPLY));
        btnPanel.add(makeButton("/", Operation.DIVIDE));

        GridBagConstraints btnRow = new GridBagConstraints();
        btnRow.gridy     = 3;
        btnRow.fill      = GridBagConstraints.HORIZONTAL;
        btnRow.gridwidth = GridBagConstraints.REMAINDER;
        btnRow.insets    = new Insets(8, 0, 8, 0);
        main.add(btnPanel, btnRow);

        labelConst.gridy = 4; fieldConst.gridy = 4;
        main.add(resultLabel, labelConst);
        main.add(resultScroll, fieldConst);

        updateLabels();
        setContentPane(main);
        setPreferredSize(new Dimension(450,300));
        pack();
        setLocationRelativeTo(null);
    }

    private void whenLanguageChanged() {
        number1Field.setText("");
        number2Field.setText("");
        resultArea.setText("");
        updateLabels();
    }

    private void updateLabels() {
        setTitle(label(LabelKey.TITLE));
        languageLabel.setText(label(LabelKey.LBL_LANGUAGE));
        number1Label .setText(label(LabelKey.LBL_NUMBER1));
        number2Label .setText(label(LabelKey.LBL_NUMBER2));
        resultLabel  .setText(label(LabelKey.LBL_RESULT));
    }

    private JButton makeButton(String label, Operation operation) {
        JButton btn = new JButton(label);
        btn.addActionListener(e -> calculate(operation));
        return btn;
    }

    private void calculate(Operation operation) {

        try {
            Locale locale = activeLocale();
            String input1 = number1Field.getText().trim();
            String input2 = number2Field.getText().trim();

            long number1 = parse(input1, locale);
            long number2 = parse(input2, locale);
            long result = calculatorService.calculate(number1, number2, operation);

            boolean bothNumeric = isNumeric(input1) && isNumeric(input2);
            String text = bothNumeric ? String.valueOf(result) : converterService.numberToWords(result, locale);
            resultArea.setText(text);
            resultArea.setCaretPosition(0);

            log.info(operation + "(" + number1 + ", " + number2 + ") = " + result);

        }
        catch (ArithmeticException e) {
            showError(label(LabelKey.ERR_DIVISION));
        }
        catch (IllegalArgumentException e) {
            String message = e.getMessage();
            String localized = (message != null && message.contains("Unrecognized")) ? label(LabelKey.ERR_UNKNOWN) + message.substring(message.indexOf("'")) : label(LabelKey.ERR_EMPTY);
            showError(localized);
        }
        catch (Exception e) {
            log.warning("Calculation failed: " + e.getMessage());
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        log.warning("Error: " + message);
        JOptionPane.showMessageDialog(this, message, label(LabelKey.ERR_TITLE), JOptionPane.ERROR_MESSAGE);
    }

    private long parse(String input, Locale locale) {

        if (input.isEmpty()) {
            throw new IllegalArgumentException("empty");
        }
        try {
            return Long.parseLong(input);
        }
        catch (NumberFormatException e) {
            return converterService.wordsToNumber(input, locale);
        }
    }

    private String label(LabelKey key) {
        return LABELS.get(languageSelector.getSelectedItem()).get(key);
    }

    private Locale activeLocale() {
        return LOCALES.get(languageSelector.getSelectedItem());
    }

    private boolean isNumeric(String s) {
        try {
            Long.parseLong(s);
            return true;
        }
        catch (NumberFormatException e) {
            return false;
        }
    }
}