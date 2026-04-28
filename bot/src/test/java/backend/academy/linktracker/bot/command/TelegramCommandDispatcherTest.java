package backend.academy.linktracker.bot.command;

import static org.junit.jupiter.api.Assertions.assertEquals;

import backend.academy.linktracker.bot.properties.TelegramMessagesProperties;
import java.util.List;
import org.junit.jupiter.api.Test;

class TelegramCommandDispatcherTest {

    @Test
    void dispatch_shouldCallMatchingCommand() {
        TelegramCommand start = new TelegramCommand() {
            @Override
            public String name() {
                return "/start";
            }

            @Override
            public String description() {
                return "Начало работы";
            }

            @Override
            public String handle(long chatId, String arguments) {
                return "started:" + chatId + ":" + arguments;
            }
        };

        TelegramCommandDispatcher dispatcher =
                new TelegramCommandDispatcher(List.of(start), new UnknownCommandMessageProvider(messages("unknown")));

        String result = dispatcher.dispatch(11L, "/start", "arg1");

        assertEquals("started:11:arg1", result);
    }

    @Test
    void dispatch_shouldReturnUnknownMessageForUnsupportedCommand() {
        TelegramCommand start = new TelegramCommand() {
            @Override
            public String name() {
                return "/start";
            }

            @Override
            public String description() {
                return "Начало работы";
            }

            @Override
            public String handle(long chatId, String arguments) {
                return "started";
            }
        };

        TelegramCommandDispatcher dispatcher = new TelegramCommandDispatcher(
                List.of(start), new UnknownCommandMessageProvider(messages("Неизвестная команда")));

        String result = dispatcher.dispatch(11L, "/help", "");

        assertEquals("Неизвестная команда", result);
    }

    private TelegramMessagesProperties messages(String unknown) {
        TelegramMessagesProperties properties = new TelegramMessagesProperties();
        properties.setUnknown(unknown);
        return properties;
    }
}
