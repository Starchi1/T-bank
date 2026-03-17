package backend.academy.linktracker.bot.command;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class TelegramCommandDispatcherTest {

    @Test
    void dispatchReturnsCommandResponseForKnownCommand() {
        TelegramCommand startCommand = new TelegramCommand() {
            @Override
            public String name() {
                return "/start";
            }

            @Override
            public String description() {
                return "Начало работы";
            }

            @Override
            public String handle() {
                return "start-response";
            }
        };

        UnknownCommandMessageProvider unknownCommandMessageProvider = new UnknownCommandMessageProvider();
        TelegramCommandDispatcher dispatcher =
                new TelegramCommandDispatcher(List.of(startCommand), unknownCommandMessageProvider);

        String response = dispatcher.dispatch("/start");

        assertEquals("start-response", response);
    }

    @Test
    void dispatchReturnsUnknownMessageForUnknownCommand() {
        TelegramCommand startCommand = new TelegramCommand() {
            @Override
            public String name() {
                return "/start";
            }

            @Override
            public String description() {
                return "Начало работы";
            }

            @Override
            public String handle() {
                return "start-response";
            }
        };

        UnknownCommandMessageProvider unknownCommandMessageProvider = new UnknownCommandMessageProvider();
        TelegramCommandDispatcher dispatcher =
                new TelegramCommandDispatcher(List.of(startCommand), unknownCommandMessageProvider);

        String response = dispatcher.dispatch("/unknown");

        assertEquals("Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.", response);
    }
}
