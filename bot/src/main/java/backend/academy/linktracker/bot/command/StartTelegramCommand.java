package backend.academy.linktracker.bot.command;

import org.springframework.stereotype.Component;

@Component
public class StartTelegramCommand implements TelegramCommand {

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
        return "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды.";
    }
}
