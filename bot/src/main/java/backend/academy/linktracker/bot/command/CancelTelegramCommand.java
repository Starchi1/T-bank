package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.dialog.TrackDialogHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CancelTelegramCommand implements TelegramCommand {

    private final TrackDialogHandler trackDialogHandler;

    @Override
    public String name() {
        return "/cancel";
    }

    @Override
    public String description() {
        return "Отменить текущий диалог";
    }

    @Override
    public String handle(long chatId, String arguments) {
        return trackDialogHandler.cancel(chatId);
    }
}
