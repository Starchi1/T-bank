package backend.academy.linktracker.bot.command;

import org.springframework.stereotype.Component;

@Component
public class UnknownCommandMessageProvider {

    public String getMessage() {
        return "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.";
    }
}
