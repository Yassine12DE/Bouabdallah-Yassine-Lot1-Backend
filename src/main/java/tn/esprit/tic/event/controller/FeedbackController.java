package tn.esprit.tic.event.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.tic.event.dao.entity.Feedback;
import tn.esprit.tic.event.service.FeedbackService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @GetMapping
    public ResponseEntity<List<Feedback>> getAllFeedback() {
        List<Feedback> feedbacks = feedbackService.getAllFeedback();
        return ResponseEntity.ok(feedbacks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Feedback> getFeedbackById(@PathVariable Long id) {
        Optional<Feedback> feedback = feedbackService.getFeedbackById(id);
        return feedback.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<Feedback>> getFeedbackByEventId(@PathVariable Long eventId) {
        List<Feedback> feedbacks = feedbackService.getFeedbackByEventId(eventId);
        return ResponseEntity.ok(feedbacks);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Feedback>> getFeedbackByUserId(@PathVariable Long userId) {
        List<Feedback> feedbacks = feedbackService.getFeedbackByUserId(userId);
        return ResponseEntity.ok(feedbacks);
    }

    @PostMapping
    public ResponseEntity<Feedback> createFeedback(
            @RequestParam Integer userId,
            @RequestParam Long eventId,
            @RequestParam int rating,
            @RequestParam String comment) throws Exception {
        Feedback feedback = feedbackService.createFeedback(userId, eventId, rating, comment);
        if (feedback != null) {
            return ResponseEntity.ok(feedback);
        }
        return ResponseEntity.badRequest().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFeedback(@PathVariable Long id) {
        feedbackService.deleteFeedback(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/event/{eventId}/average-rating")
    public ResponseEntity<Double> getAverageRatingForEvent(@PathVariable Long eventId) {
        double averageRating = feedbackService.getAverageRatingForEvent(eventId);
        return ResponseEntity.ok(averageRating);
    }

    @GetMapping("/event/{eventId}/count")
    public ResponseEntity<Integer> getFeedbackCountForEvent(@PathVariable Long eventId) {
        int count = feedbackService.getFeedbackCountForEvent(eventId);
        return ResponseEntity.ok(count);
    }
}