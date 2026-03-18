package uz.pdp.online_university.utils;

import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.reactions.SetMessageReaction;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.reactions.ReactionTypeEmoji;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public class InlineKeyboards {

    public static InlineKeyboardButton button(String text, String callBackDate) {
        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText(text);
        button.setCallbackData(callBackDate);
        return button;
    }

    public static InlineKeyboardButton button(String text, String url, boolean boolUrl) {
        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText(text);
        if (boolUrl) {
            button.setUrl(url);
        }
        return button;
    }

    public static List<InlineKeyboardButton> row(InlineKeyboardButton... inlineKeyboardButtons) {
        return new LinkedList<>(Arrays.asList(inlineKeyboardButtons));
    }

    @SafeVarargs
    public static List<List<InlineKeyboardButton>> collection(List<InlineKeyboardButton>... rows) {
        return new LinkedList<>(Arrays.asList(rows));
    }

    public static InlineKeyboardMarkup keyboardMarkup(List<List<InlineKeyboardButton>> collections) {
        InlineKeyboardMarkup keyboardMarkup = new InlineKeyboardMarkup();
        keyboardMarkup.setKeyboard(collections);
        return keyboardMarkup;
    }

    public static SetMessageReaction addReaction(Long chatId, Integer messageId, String emoji) {
        SetMessageReaction reaction = new SetMessageReaction();
        reaction.setChatId(chatId);
        reaction.setMessageId(messageId);
        reaction.setReactionTypes(List.of(
                ReactionTypeEmoji.builder()
                        .emoji(emoji)
                        .build()
        ));

        return reaction;
    }
    public static SetMessageReaction addReaction(String chatId, Integer messageId, String emoji) {
        SetMessageReaction reaction = new SetMessageReaction();
        reaction.setChatId(chatId);
        reaction.setMessageId(messageId);
        reaction.setReactionTypes(List.of(
                ReactionTypeEmoji.builder()
                        .emoji(emoji)
                        .build()
        ));

        return reaction;
    }

    public static AnswerCallbackQuery alertMessage(CallbackQuery callbackQuery, String alertMessageText) {
        String callbackQueryId = callbackQuery.getId();
        AnswerCallbackQuery answerCallbackQuery = new AnswerCallbackQuery();
        answerCallbackQuery.setShowAlert(true);
        answerCallbackQuery.setText(alertMessageText);
        answerCallbackQuery.setCallbackQueryId(callbackQueryId);
        return answerCallbackQuery;
    }
}
