package uz.pdp.online_university.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import uz.pdp.online_university.exception.InvalidOperationException;
import uz.pdp.online_university.service.TelegramBotService;
import uz.pdp.online_university.utils.MessageExecutor;

import static uz.pdp.online_university.utils.InlineKeyboards.addReaction;
import static uz.pdp.online_university.utils.InlineKeyboards.alertMessage;

@Component
public class BotConfig extends TelegramLongPollingBot {

    private final String BOT_TOKEN;
    private final String BOT_USERNAME;
    private final TelegramBotService telegramBotService;
    private final MessageExecutor messageExecutor;

    public BotConfig(
            @Value("${bot.token}") String botToken,
            @Value("${bot.username}") String botUsername, TelegramBotService telegramBotService,
            MessageExecutor messageExecutor) {
        super(botToken);
        this.BOT_TOKEN = botToken;
        this.BOT_USERNAME = botUsername;
        this.telegramBotService = telegramBotService;
        this.messageExecutor = messageExecutor;
    }

    @Override
    public void onUpdateReceived(Update update) {

        if (update.hasCallbackQuery()) {
            CallbackQuery callbackQuery = update.getCallbackQuery();
            Message message = (Message) callbackQuery.getMessage();
            if (message != null) {
                try {
                    String data = callbackQuery.getData();
                    String[] split = data.split("/");
                    telegramBotService.editMessage(message.getMessageId(), Long.parseLong(split[3]), split[4]);
                } catch (InvalidOperationException e) {
//                    messageExecutor.execute(addReaction(message.getChatId(), message.getMessageId(), "\uD83E\uDD28"));
                    messageExecutor.execute(alertMessage(callbackQuery, e.getMessage()));
                }
            }
        }

    }

    @Override
    public String getBotUsername() {
        return BOT_USERNAME;
    }
}