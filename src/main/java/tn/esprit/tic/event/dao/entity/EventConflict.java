package tn.esprit.tic.event.dao.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
@Data
@Entity
@Table(name = "event_conflicts")
public class EventConflict {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;


    @ManyToOne
    @JoinColumn(name = "conflicting_event_id", nullable = false)
    private Event conflictingEvent;

    private String conflictType; // SCHEDULE, LOCATION, RESOURCE, etc.
    private String severity; // LOW, MEDIUM, HIGH
    private LocalDateTime detectedAt;

    @Column(length = 1000)
    private String suggestedSolution;

}
