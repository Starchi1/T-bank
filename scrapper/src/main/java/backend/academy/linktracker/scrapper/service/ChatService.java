package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.api.error.ConflictException;
import backend.academy.linktracker.scrapper.api.error.NotFoundException;
import backend.academy.linktracker.scrapper.store.InMemoryStore;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final InMemoryStore store;

    public void register(long chatId) {
        boolean added = store.chats.add(chatId);
        store.chatToUrls.putIfAbsent(chatId, ConcurrentHashMap.newKeySet());
        if (!added) {
            throw new ConflictException("Чат уже существует");
        }
    }

    public void delete(long chatId) {
        boolean existed = store.chats.remove(chatId);
        store.chatToUrls.remove(chatId);
        if (!existed) {
            throw new NotFoundException("Чат не существует");
        }
    }

    public void ensureExists(long chatId) {
        if (!store.chats.contains(chatId)) {
            throw new NotFoundException("Чат не существует");
        }
    }
}
