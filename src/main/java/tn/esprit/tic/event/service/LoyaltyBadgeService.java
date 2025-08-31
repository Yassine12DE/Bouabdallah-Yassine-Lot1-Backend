package tn.esprit.tic.event.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.esprit.tic.event.dao.entity.LoyaltyBadge;
import tn.esprit.tic.event.dao.entity.User;
import tn.esprit.tic.event.dao.repository.LoyaltyBadgeRepository;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class LoyaltyBadgeService {

    @Autowired
    private LoyaltyBadgeRepository loyaltyBadgeRepository;

    @Autowired
    private UserService userService;

    public Optional<LoyaltyBadge> getLoyaltyBadgeByUserId(Long userId) {
        return loyaltyBadgeRepository.findByUserId(userId);
    }

    public LoyaltyBadge addPoints(Long userId, int points) throws Exception {
        Optional<LoyaltyBadge> optionalBadge = loyaltyBadgeRepository.findByUserId(userId);
        if (optionalBadge.isPresent()) {
            LoyaltyBadge badge = optionalBadge.get();
            badge.setPoints(badge.getPoints() + points);
            badge.setLastUpdated(LocalDateTime.now());

            // Update badge level based on points
            updateBadgeLevel(badge);

            return loyaltyBadgeRepository.save(badge);
        }else{
            User user = userService.getUserById(Math.toIntExact(userId));
            LoyaltyBadge newLoyaltyBadge = LoyaltyBadge.builder()
                    .badgeLevel("BRONZE")
                    .user(user)
                    .points(points)
                    .lastUpdated(LocalDateTime.now())
                    .build();
            updateBadgeLevel(newLoyaltyBadge);
            return loyaltyBadgeRepository.save(newLoyaltyBadge);
        }

    }

    public LoyaltyBadge redeemPoints(Long userId, int points) {
        Optional<LoyaltyBadge> optionalBadge = loyaltyBadgeRepository.findByUserId(userId);
        if (optionalBadge.isPresent()) {
            LoyaltyBadge badge = optionalBadge.get();
            if (badge.getPoints() >= points) {
                badge.setPoints(badge.getPoints() - points);
                badge.setLastUpdated(LocalDateTime.now());
                return loyaltyBadgeRepository.save(badge);
            }
        }
        return null;
    }

    private void updateBadgeLevel(LoyaltyBadge badge) {
        int points = badge.getPoints();
        String level;

        if (points >= 1000) {
            level = "PLATINUM";
        } else if (points >= 500) {
            level = "GOLD";
        } else if (points >= 200) {
            level = "SILVER";
        } else {
            level = "BRONZE";
        }

        badge.setBadgeLevel(level);

        // Add achievements based on points
        StringBuilder achievements = new StringBuilder();
        if (points >= 50) achievements.append("First events attended, ");
        if (points >= 100) achievements.append("Regular participant, ");
        if (points >= 200) achievements.append("Silver member, ");
        if (points >= 500) achievements.append("Gold member, ");
        if (points >= 1000) achievements.append("Platinum elite, ");

        if (!achievements.isEmpty()) {
            achievements.setLength(achievements.length() - 2); // Remove trailing comma
        }

        badge.setAchievements(achievements.toString());
    }

    public LoyaltyBadge resetPoints(Long userId) {
        Optional<LoyaltyBadge> optionalBadge = loyaltyBadgeRepository.findByUserId(userId);
        if (optionalBadge.isPresent()) {
            LoyaltyBadge badge = optionalBadge.get();
            badge.setPoints(0);
            badge.setBadgeLevel("BRONZE");
            badge.setAchievements("Points reset");
            badge.setLastUpdated(LocalDateTime.now());
            return loyaltyBadgeRepository.save(badge);
        }
        return null;
    }
}
