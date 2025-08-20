package tn.esprit.tic.event.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.tic.event.dao.entity.LoyaltyBadge;

import java.util.Optional;

public interface LoyaltyBadgeRepository extends JpaRepository<LoyaltyBadge,Long> {
    Optional<LoyaltyBadge> findByUserId(Long userId);
}
