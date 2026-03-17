package backend.academy.linktracker.bot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;

class TelegramCommandHandlerTest {

    @Test
    void extractCommandReturnsNullForNullUpdate() {
        assertNull(TelegramCommandHandler.extractCommand(null));
    }

    @Test
    void extractCommandReturnsNullWhenMessageIsMissing() {
        Update update = new Update();
        assertNull(TelegramCommandHandler.extractCommand(update));
    }

    @Test
    void extractCommandReturnsNullWhenTextIsMissing() throws Exception {
        Update update = new Update();
        Message message = new Message();

        setField(update, "message", message);

        assertNull(TelegramCommandHandler.extractCommand(update));
    }

    @Test
    void extractCommandReturnsCommand() throws Exception {
        Update update = new Update();
        Message message = new Message();

        setField(update, "message", message);
        setField(message, "text", "/start");

        assertEquals("/start", TelegramCommandHandler.extractCommand(update));
    }

    @Test
    void extractCommandRemovesBotSuffixAndArguments() throws Exception {
        Update update = new Update();
        Message message = new Message();

        setField(update, "message", message);
        setField(message, "text", "/start@test_bot arg1 arg2");

        assertEquals("/start", TelegramCommandHandler.extractCommand(update));
    }

    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = findField(target.getClass(), fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static Field findField(Class<?> type, String fieldName) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(fieldName);
    }
}
