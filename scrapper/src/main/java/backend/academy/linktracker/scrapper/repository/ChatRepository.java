package backend.academy.linktracker.scrapper.repository;

public interface ChatRepository {
    boolean add(long chatId);

    boolean exists(long chatId);

    boolean remove(long chatId);
}
