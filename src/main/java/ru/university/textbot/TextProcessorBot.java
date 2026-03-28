package ru.university.textbot;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.university.textbot.config.BotConfig;
import ru.university.textbot.processor.TextProcessor;
import ru.university.textbot.processor.ProcessorResult;

public class TextProcessorBot implements LongPollingSingleThreadUpdateConsumer {
    private final TelegramClient telegramClient;

    private int totalAbbreviations = 0;
    private String longestAbbreviation = "";
    private String shortestAbbreviation = "";

    public TextProcessorBot() {
        telegramClient = new OkHttpTelegramClient(BotConfig.BOT_TOKEN);
    }

    @Override
    public void consume(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();

            String answer;

            if (messageText.equals("/start")) {
                answer = "Привет! Я бот, который создаёт аббревиатуру из первых букв каждого слова.\n\n" +
                        "⚠️ Правила:\n" +
                        "• Нужно минимум 2 слова\n" +
                        "• Каждое слово должно быть из 2+ букв\n\n" +
                        "📝 Пример: \"Объектно Ориентированное Программирование\" → \"ООП\"\n\n" +
                        "Используй /help для справки или /stats для статистики";
            } else if (messageText.equals("/help")) {
                answer = "🤖 **Как пользоваться ботом**\n\n" +
                        "Просто отправь мне фразу из нескольких слов, и я создам аббревиатуру из первых букв.\n\n" +
                        "**Примеры:**\n" +
                        "• `Java Programming Language` → `JPL`\n" +
                        "• `Московский Государственный Университет` → `МГУ`\n\n" +
                        "**Команды:**\n" +
                        "/start — приветствие\n" +
                        "/help — эта справка\n" +
                        "/stats — статистика работы";
            } else if (messageText.equals("/stats")) {
                answer = getStats();
            } else {
                ProcessorResult result = TextProcessor.process(messageText);

                if (result.isSuccess()) {
                    String abbreviation = result.getAbbreviation();
                    updateStatistics(abbreviation);
                    answer = "🔤 **Аббревиатура:** " + abbreviation;
                } else {
                    answer = result.getErrorMessage();
                }
            }

            sendText(chatId, answer);
        }
    }

    private void updateStatistics(String abbreviation) {
        totalAbbreviations++;

        if (longestAbbreviation.isEmpty() || abbreviation.length() > longestAbbreviation.length()) {
            longestAbbreviation = abbreviation;
        }

        if (shortestAbbreviation.isEmpty() || abbreviation.length() < shortestAbbreviation.length()) {
            shortestAbbreviation = abbreviation;
        }
    }

    private String getStats() {
        if (totalAbbreviations == 0) {
            return "📊 **Статистика**\n\n" +
                    "Пока не создано ни одной аббревиатуры.\n" +
                    "Отправь мне фразу из нескольких слов, и я создам первую!";
        }

        return "📊 **Статистика**\n\n" +
                " **Всего создано:** " + totalAbbreviations + "\n\n" +
                " **Самая длинная:**\n" +
                "   `" + longestAbbreviation + "` (" + longestAbbreviation.length() + " букв)\n\n" +
                " **Самая короткая:**\n" +
                "   `" + shortestAbbreviation + "` (" + shortestAbbreviation.length() + " буквы)";
    }

    private void sendText(long chatId, String text) {
        SendMessage reply = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .parseMode("Markdown")
                .build();

        try {
            telegramClient.execute(reply);
        } catch (TelegramApiException e) {
            System.err.println("❌ Ошибка при отправке сообщения: " + e.getMessage());
        }
    }
}