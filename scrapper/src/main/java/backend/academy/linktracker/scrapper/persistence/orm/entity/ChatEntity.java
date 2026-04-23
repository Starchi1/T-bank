package backend.academy.linktracker.scrapper.persistence.orm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "chats")
public class ChatEntity {

    @Id
    private Long id;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
