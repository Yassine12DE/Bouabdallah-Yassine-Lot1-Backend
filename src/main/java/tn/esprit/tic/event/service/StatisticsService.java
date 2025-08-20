package tn.esprit.tic.event.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.esprit.tic.event.dao.entity.Event;
import tn.esprit.tic.event.dao.entity.Feedback;
import tn.esprit.tic.event.dao.entity.Reservation;
import tn.esprit.tic.event.dao.entity.enums.EventCategory;
import tn.esprit.tic.event.dao.entity.enums.ReservationStatus;
import tn.esprit.tic.event.dao.repository.EventRepository;
import tn.esprit.tic.event.dao.repository.FeedBackRepository;
import tn.esprit.tic.event.dao.repository.ReservationRepository;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class StatisticsService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private FeedBackRepository feedbackRepository;

    @Autowired
    private EventService eventService;

    @Autowired
    private FeedbackService feedbackService;

    public Map<String, Object> getEventStatistics(Long eventId) {
        Map<String, Object> stats = new HashMap<>();

        // Basic event stats
        Optional<Event> optionalEvent = eventService.getEventById(eventId);
        if (optionalEvent.isPresent()) {
            Event event = optionalEvent.get();
            stats.put("event", event);

            // Reservation stats
            List<Reservation> reservations = reservationRepository.findByEventId(eventId);
            long confirmedReservations = reservations.stream()
                    .filter(r -> r.getStatus() == ReservationStatus.CONFIRMED)
                    .count();
            long waitlistReservations = reservations.stream()
                    .filter(r -> r.getStatus() == ReservationStatus.WAITLIST)
                    .count();

            stats.put("totalReservations", reservations.size());
            stats.put("confirmedReservations", confirmedReservations);
            stats.put("waitlistReservations", waitlistReservations);
            stats.put("attendanceRate", event.getCapacity() > 0 ?
                    (confirmedReservations * 100.0 / event.getCapacity()) : 0);

            // Feedback stats
            double averageRating = feedbackService.getAverageRatingForEvent(eventId);
            int feedbackCount = feedbackService.getFeedbackCountForEvent(eventId);

            stats.put("averageRating", averageRating);
            stats.put("feedbackCount", feedbackCount);

            // Sentiment analysis
            List<Feedback> feedbacks = feedbackRepository.findByEventId(eventId);
            long positive = feedbacks.stream().filter(f -> "POSITIVE".equals(f.getSentiment())).count();
            long neutral = feedbacks.stream().filter(f -> "NEUTRAL".equals(f.getSentiment())).count();
            long negative = feedbacks.stream().filter(f -> "NEGATIVE".equals(f.getSentiment())).count();

            stats.put("positiveFeedback", positive);
            stats.put("neutralFeedback", neutral);
            stats.put("negativeFeedback", negative);
        }

        return stats;
    }

    public Map<String, Object> getOverallStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // Total events
        long totalEvents = eventRepository.count();
        stats.put("totalEvents", totalEvents);

        // Upcoming events
        List<Event> upcomingEvents = eventRepository.findByStartDateTimeAfter(LocalDateTime.now());
        stats.put("upcomingEvents", upcomingEvents.size());

        // Total reservations
        long totalReservations = reservationRepository.count();
        stats.put("totalReservations", totalReservations);

        // Events by category
        Map<EventCategory, Long> eventsByCategory = new HashMap<>();
        for (EventCategory category : EventCategory.values()) {
            long count = eventRepository.countByCategory(category);
            eventsByCategory.put(category, count);
        }
        stats.put("eventsByCategory", eventsByCategory);

        // Monthly events
        Map<Month, Long> eventsByMonth = new HashMap<>();
        List<Event> allEvents = eventRepository.findAll();
        for (Event event : allEvents) {
            Month month = event.getStartDateTime().getMonth();
            eventsByMonth.put(month, eventsByMonth.getOrDefault(month, 0L) + 1);
        }
        stats.put("eventsByMonth", eventsByMonth);

        return stats;
    }

    public Map<String, Object> getFinancialStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // Calculate total revenue from confirmed reservations
        double totalRevenue = 0;
        List<Reservation> confirmedReservations = reservationRepository.findByStatus(ReservationStatus.CONFIRMED);

        for (Reservation reservation : confirmedReservations) {
            Event event = reservation.getEvent();
            if (event.getPrice() != null) {
                totalRevenue += event.getPrice() * reservation.getNumberOfSeats();
            }
        }

        stats.put("totalRevenue", totalRevenue);
        stats.put("totalTransactions", confirmedReservations.size());

        // Revenue by event category
        Map<EventCategory, Double> revenueByCategory = new HashMap<>();
        for (Reservation reservation : confirmedReservations) {
            Event event = reservation.getEvent();
            if (event.getPrice() != null) {
                double amount = event.getPrice() * reservation.getNumberOfSeats();
                revenueByCategory.put(
                        event.getCategory(),
                        revenueByCategory.getOrDefault(event.getCategory(), 0.0) + amount
                );
            }
        }
        stats.put("revenueByCategory", revenueByCategory);

        return stats;
    }
}