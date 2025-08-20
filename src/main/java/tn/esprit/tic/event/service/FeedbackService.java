package tn.esprit.tic.event.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.esprit.tic.event.dao.entity.Event;
import tn.esprit.tic.event.dao.entity.Feedback;
import tn.esprit.tic.event.dao.entity.User;
import tn.esprit.tic.event.dao.repository.FeedBackRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class FeedbackService {

    @Autowired
    private FeedBackRepository feedbackRepository;

    @Autowired
    private EventService eventService;

    @Autowired
    private UserService userService;

    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    public Optional<Feedback> getFeedbackById(Long id) {
        return feedbackRepository.findById(id);
    }

    public List<Feedback> getFeedbackByEventId(Long eventId) {
        return feedbackRepository.findByEventId(eventId);
    }

    public List<Feedback> getFeedbackByUserId(Long userId) {
        return feedbackRepository.findByUserId(userId);
    }

    public Feedback createFeedback(Integer userId, Long eventId, int rating, String comment) throws Exception {
        Optional<User> optionalUser = Optional.ofNullable(userService.getUserById(userId));
        Optional<Event> optionalEvent = eventService.getEventById(eventId);

        if (optionalUser.isPresent() && optionalEvent.isPresent()) {
            Feedback feedback = new Feedback();
            feedback.setUser(optionalUser.get());
            feedback.setEvent(optionalEvent.get());
            feedback.setRating(rating);
            feedback.setComment(comment);
            feedback.setFeedbackDate(LocalDateTime.now());

            // Simple sentiment analysis (in a real app, you might use an AI service)
            String sentiment = analyzeSentiment(comment, rating);
            feedback.setSentiment(sentiment);

            return feedbackRepository.save(feedback);
        }
        return null;
    }

    public void deleteFeedback(Long id) {
        feedbackRepository.deleteById(id);
    }

    public double getAverageRatingForEvent(Long eventId) {
        List<Feedback> feedbacks = feedbackRepository.findByEventId(eventId);
        if (feedbacks.isEmpty()) {
            return 0;
        }

        return feedbacks.stream()
                .mapToInt(Feedback::getRating)
                .average()
                .orElse(0);
    }

    public int getFeedbackCountForEvent(Long eventId) {
        return feedbackRepository.countByEventId(eventId);
    }

    private String analyzeSentiment(String comment, int rating) {
        // Simple sentiment analysis based on rating and keywords
        if (rating >= 4) {
            return "POSITIVE";
        } else if (rating == 3) {
            return "NEUTRAL";
        } else {
            // Check for positive words even with low rating
            if (comment != null) {
                String lowerComment = comment.toLowerCase();
                if (lowerComment.contains("good") || lowerComment.contains("great") ||
                        lowerComment.contains("excellent") || lowerComment.contains("awesome")) {
                    return "POSITIVE";
                }
            }
            return "NEGATIVE";
        }
    }
}