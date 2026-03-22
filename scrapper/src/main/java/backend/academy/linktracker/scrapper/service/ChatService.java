package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.api.error.ChatNotFoundException;
import backend.academy.linktracker.scrapper.domain.repository.ChatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatRepository chatRepository;

    public void register(long chatId) {
        if (!chatRepository.exists(chatId)) {
            chatRepository.create(chatId);
        }
    }

    public void delete(long chatId) {
        if (!chatRepository.exists(chatId)) {
            throw new ChatNotFoundException("Чат не существует");
        }

        chatRepository.delete(chatId);
    }

    public void ensureExists(long chatId) {
        if (!chatRepository.exists(chatId)) {
            throw new ChatNotFoundException("Чат не существует");
        }
    }
}
