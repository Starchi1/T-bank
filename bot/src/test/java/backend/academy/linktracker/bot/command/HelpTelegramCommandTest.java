package backend.academy.linktracker.bot.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class HelpTelegramCommandTest {

    @Test
    void handleBuildsHelpMessageFromCommands() {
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
                return "start";
            }
        };

        TelegramCommand helpDependency = new TelegramCommand() {
            @Override
            public String name() {
                return "/help";
            }

            @Override
            public String description() {
                return "Список команд";
            }

            @Override
            public String handle() {
                return "help";
            }
        };

        HelpTelegramCommand helpCommand = new HelpTelegramCommand(List.of(startCommand, helpDependency));

        String result = helpCommand.handle();

        assertTrue(result.startsWith("Доступные команды:\n"));
        assertTrue(result.contains("/help — Список команд"));
        assertTrue(result.contains("/start — Начало работы"));
    }

    @Test
    void handleReturnsCommandsInSortedOrder() {
        TelegramCommand zCommand = new TelegramCommand() {
            @Override
            public String name() {
                return "/zeta";
            }

            @Override
            public String description() {
                return "Zeta";
            }

            @Override
            public String handle() {
                return "zeta";
            }
        };

        TelegramCommand aCommand = new TelegramCommand() {
            @Override
            public String name() {
                return "/alpha";
            }

            @Override
            public String description() {
                return "Alpha";
            }

            @Override
            public String handle() {
                return "alpha";
            }
        };

        HelpTelegramCommand helpCommand = new HelpTelegramCommand(List.of(zCommand, aCommand));

        String result = helpCommand.handle();

        assertEquals("""
                Доступные команды:
                /alpha — Alpha
                /zeta — Zeta
                """.trim(), result);
    }
}
