package backend.academy.linktracker.bot;

import lombok.experimental.UtilityClass;

@UtilityClass
public class TelegramMessages {

    public static final String START = "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды.";

    public static final String HELP = """
        Доступные команды:
        /start — начало работы
        /help — список команд
        /track — начать отслеживание ссылки (в диалоге)
        /untrack <url> — прекратить отслеживание ссылки
        /list [tag] — список ссылок (можно фильтровать по тегу)
        /cancel — отменить текущий диалог
        """;

    public static final String UNKNOWN =
            "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.";

    public static final String TRACK_START =
            "Пришлите ссылку для отслеживания (например https://github.com/user/repo). Или /cancel для отмены.";

    public static final String TRACK_ASK_TAGS =
            "Теперь пришлите теги через запятую (например: работа, баг). Можно отправить '-' чтобы пропустить. Или /cancel.";

    public static final String TRACK_CANCELED = "Ок, отменил.";

    public static final String INVALID_LINK = "Ссылка некорректна. Пришлите корректную ссылку (http/https).";

    public static final String ALREADY_TRACKED = "Ссылка уже отслеживается";

    public static final String TRACK_ADDED = "Ссылка добавлена в отслеживание.";

    public static final String UNTRACK_USAGE = "Использование: /untrack <url>";

    public static final String UNTRACK_DONE = "Ссылка удалена из отслеживания.";

    public static final String UNTRACK_NOT_FOUND = "Ссылка не найдена в ваших подписках.";

    public static final String LIST_EMPTY = "Список отслеживаемых ссылок пуст.";
}
