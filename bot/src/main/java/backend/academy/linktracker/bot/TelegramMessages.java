package backend.academy.linktracker.bot;

import lombok.experimental.UtilityClass;

@UtilityClass
public class TelegramMessages {

    public static final String START = "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды.";

    public static final String HELP = "Доступные команды:\n" + "/start — начало работы\n" + "/help — список команд";

    public static final String UNKNOWN =
            "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.";
}
