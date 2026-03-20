package backend.academy.linktracker.bot.command;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class TelegramCommandDispatcher {

    private final Map<String, TelegramCommand> commands;
    private final UnknownCommandMessageProvider unknownCommandMessageProvider;

    public TelegramCommandDispatcher(
            List<TelegramCommand> commands, UnknownCommandMessageProvider unknownCommandMessageProvider) {
        this.commands = commands.stream().collect(Collectors.toMap(TelegramCommand::name, Function.identity()));
        this.unknownCommandMessageProvider = unknownCommandMessageProvider;
    }

    public String dispatch(long chatId, String commandName, String arguments) {
        TelegramCommand command = commands.get(commandName);

        if (command == null) {
            return unknownCommandMessageProvider.getMessage();
        }

        return command.handle(chatId, arguments);
    }

    public List<TelegramCommand> getSupportedCommands() {
        return commands.values().stream()
                .sorted(java.util.Comparator.comparing(TelegramCommand::name))
                .toList();
    }
}
