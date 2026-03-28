package ru.university.textbot.processor;

public class TextProcessor {

    public static ProcessorResult process(String text) {
        if (text == null || text.trim().isEmpty()) {
            return ProcessorResult.error("❌ Текст не может быть пустым");
        }

        String[] words = text.trim().split("\\s+");

        // Проверка количества слов
        if (words.length < 2) {
            return ProcessorResult.error("❌ Нужно хотя бы 2 слова. Сейчас: " + words.length);
        }

        // Проверка длины
        for (String word : words) {
            if (word.length() < 2) {
                return ProcessorResult.error("❌ Каждое слово должно быть из 2+ букв. \"" + word + "\" слишком короткое");
            }
        }

        // Создаём аббревиатуру
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            result.append(Character.toUpperCase(word.charAt(0)));
        }

        return ProcessorResult.success(result.toString());
    }
}