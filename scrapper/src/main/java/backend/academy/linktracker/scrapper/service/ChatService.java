package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.api.error.ChatAlreadyExistsException;
import backend.academy.linktracker.scrapper.api.error.ChatNotFoundException;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatRepository chatRepository;

    public void register(long chatId) {
        boolean added = chatRepository.add(chatId);
        if (!added) {
            throw new ChatAlreadyExistsException("Чат уже существует");
        }
    }

    public void delete(long chatId) {
        boolean removed = chatRepository.remove(chatId);
        if (!removed) {
            throw new ChatNotFoundException("Чат не существует");
        }
    }

    public void ensureExists(long chatId) {
        if (!chatRepository.exists(chatId)) {
            throw new ChatNotFoundException("Чат не существует");
        }
    }
}
