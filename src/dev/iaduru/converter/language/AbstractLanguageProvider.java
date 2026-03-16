package dev.iaduru.converter.language;

import java.util.Map;

public abstract class AbstractLanguageProvider implements LanguageProvider {

    protected long parseTokens(String words, Map<String, Long> wordMap, String thousandKey, String hundredKey) {

        long current = 0;
        long result  = 0;

        if (words == null || words.isBlank()) {
            throw new IllegalArgumentException("Input cannot be empty");
        }

        for (String word : words.trim().toLowerCase().split("\\s+")) {
            if (!wordMap.containsKey(word)) {
                try {
                    current += Long.parseLong(word);
                    continue;
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Unrecognized word: '" + word + "'");
                }
            }

            long multiplier = current == 0 ? 1 : current;
            long wordValue = wordMap.get(word);
            if (word.equals(thousandKey)) {
                result += multiplier * 1_000L;
                current = 0;
            }
            else if (word.equals(hundredKey)) {
                current = multiplier * 100L;
            }
            else if (wordValue >= 1_000_000L) {
                result += multiplier * wordValue;
                current = 0;
            }
            else {
                current += wordValue;
            }
        }

        return current + result;
    }
}