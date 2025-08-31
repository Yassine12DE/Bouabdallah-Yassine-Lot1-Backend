package tn.esprit.tic.event.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.tic.event.dao.entity.LoyaltyBadge;
import tn.esprit.tic.event.service.LoyaltyBadgeService;

import java.util.Optional;

@RestController
@RequestMapping("loyalty")
public class LoyaltyBadgeController {

    @Autowired
    private LoyaltyBadgeService loyaltyBadgeService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<LoyaltyBadge> getLoyaltyBadgeByUserId(@PathVariable Long userId) {
        Optional<LoyaltyBadge> badge = loyaltyBadgeService.getLoyaltyBadgeByUserId(userId);
        return badge.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{userId}/add-points")
    public ResponseEntity<LoyaltyBadge> addPoints(
            @PathVariable Long userId,
            @RequestParam int points) throws Exception {
        LoyaltyBadge badge = loyaltyBadgeService.addPoints(userId, points);
        if (badge != null) {
            return ResponseEntity.ok(badge);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{userId}/redeem-points")
    public ResponseEntity<LoyaltyBadge> redeemPoints(
            @PathVariable Long userId,
            @RequestParam int points) {
        LoyaltyBadge badge = loyaltyBadgeService.redeemPoints(userId, points);
        if (badge != null) {
            return ResponseEntity.ok(badge);
        }
        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/{userId}/reset")
    public ResponseEntity<LoyaltyBadge> resetPoints(@PathVariable Long userId) {
        LoyaltyBadge badge = loyaltyBadgeService.resetPoints(userId);
        if (badge != null) {
            return ResponseEntity.ok(badge);
        }
        return ResponseEntity.notFound().build();

    }
}