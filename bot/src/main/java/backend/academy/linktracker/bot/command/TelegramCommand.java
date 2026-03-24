package backend.academy.linktracker.bot.command;

public interface TelegramCommand {
    String name();

    String description();

    String handle(long chatId, String arguments);
}
