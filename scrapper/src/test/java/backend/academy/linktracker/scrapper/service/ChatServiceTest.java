package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import backend.academy.linktracker.scrapper.api.error.ChatAlreadyExistsException;
import backend.academy.linktracker.scrapper.api.error.ChatNotFoundException;
import backend.academy.linktracker.scrapper.repository.memory.InMemoryChatRepository;
import org.junit.jupiter.api.Test;

class ChatServiceTest {

    @Test
    void register_shouldCreateChat() {
        ChatService chatService = new ChatService(new InMemoryChatRepository());

        assertDoesNotThrow(() -> chatService.register(1L));
        assertDoesNotThrow(() -> chatService.ensureExists(1L));
    }

    @Test
    void register_shouldThrowWhenChatAlreadyExists() {
        ChatService chatService = new ChatService(new InMemoryChatRepository());

        chatService.register(1L);

        assertThrows(ChatAlreadyExistsException.class, () -> chatService.register(1L));
    }

    @Test
    void delete_shouldRemoveChat() {
        ChatService chatService = new ChatService(new InMemoryChatRepository());

        chatService.register(1L);
        assertDoesNotThrow(() -> chatService.delete(1L));
        assertThrows(ChatNotFoundException.class, () -> chatService.ensureExists(1L));
    }

    @Test
    void delete_shouldThrowWhenChatNotFound() {
        ChatService chatService = new ChatService(new InMemoryChatRepository());

        assertThrows(ChatNotFoundException.class, () -> chatService.delete(1L));
    }

    @Test
    void ensureExists_shouldThrowWhenChatNotFound() {
        ChatService chatService = new ChatService(new InMemoryChatRepository());

        assertThrows(ChatNotFoundException.class, () -> chatService.ensureExists(42L));
    }
}
