package backend.academy.linktracker.scrapper.api;

import backend.academy.linktracker.scrapper.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tg-chat")
@RequiredArgsConstructor
public class TgChatController {

    private final ChatService chatService;

    @PostMapping("/{id}")
    public ResponseEntity<Void> register(@PathVariable("id") long id) {
        chatService.register(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") long id) {
        chatService.delete(id);
        return ResponseEntity.ok().build();
    }
}
