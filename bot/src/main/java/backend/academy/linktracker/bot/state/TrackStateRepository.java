package backend.academy.linktracker.bot.state;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class TrackStateRepository {

    private final Map<Long, TrackState> states = new ConcurrentHashMap<>();

    public Optional<TrackState> get(long chatId) {
        return Optional.ofNullable(states.get(chatId));
    }

    public void put(long chatId, TrackState state) {
        states.put(chatId, state);
    }

    public void clear(long chatId) {
        states.remove(chatId);
    }
}
