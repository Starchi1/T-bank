package backend.academy.linktracker.scrapper.domain.repository;

public interface ChatRepository {
    boolean exists(long chatId);

    void create(long chatId);

    void delete(long chatId);
}
