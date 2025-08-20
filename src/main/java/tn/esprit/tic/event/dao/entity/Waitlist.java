package tn.esprit.tic.event.dao.entity;
import jakarta.persistence.*;
import lombok.Data;
import tn.esprit.tic.event.dao.entity.enums.WaitlistStatus;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "waitlists")
public class Waitlist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    private LocalDateTime joinDate;
    private Integer position;

    @Enumerated(EnumType.STRING)
    private WaitlistStatus status; // ACTIVE, NOTIFIED, CONVERTED, CANCELLED

    // Constructors, getters, and setters
}
