package tn.esprit.tic.event.dao.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
@Data
@Entity
@Table(name = "loyalty_badges")
public class LoyaltyBadge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private Integer points = 0;
    private String badgeLevel; // BRONZE, SILVER, GOLD, PLATINUM

    @Column(length = 1000)
    private String achievements;

    private LocalDateTime lastUpdated;

}