package backend.academy.linktracker.bot.command;

import java.util.Comparator;
import java.util.List;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
public class HelpTelegramCommand implements TelegramCommand {

    private final List<TelegramCommand> commands;

    public HelpTelegramCommand(@Lazy List<TelegramCommand> commands) {
        this.commands = commands;
    }

    @Override
    public String name() {
        return "/help";
    }

    @Override
    public String description() {
        return "Список команд";
    }

    @Override
    public String handle(long chatId, String arguments) {
        String commandList = commands.stream()
                .sorted(Comparator.comparing(TelegramCommand::name))
                .map(command -> command.name() + " - " + command.description())
                .reduce((left, right) -> left + "\n" + right)
                .orElse("Команды недоступны.");

        return "Доступные команды:\n" + commandList;
    }
}
