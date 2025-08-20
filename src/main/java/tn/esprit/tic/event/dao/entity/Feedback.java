package tn.esprit.tic.event.dao.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "feedbacks")
public class Feedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    private Integer rating; // 1-5
    private String comment;
    private LocalDateTime feedbackDate;

    // For sentiment analysis (AI feature)
    private String sentiment; // POSITIVE, NEUTRAL, NEGATIVE

    // Constructors, getters, and setters
}