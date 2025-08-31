package tn.esprit.tic.event.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.esprit.tic.event.dao.entity.Event;
import tn.esprit.tic.event.dao.entity.EventConflict;
import tn.esprit.tic.event.dao.entity.Reservation;
import tn.esprit.tic.event.dao.entity.enums.EventCategory;
import tn.esprit.tic.event.dao.entity.enums.ReservationStatus;
import tn.esprit.tic.event.dao.repository.EventConflictRepository;
import tn.esprit.tic.event.dao.repository.EventRepository;
import tn.esprit.tic.event.dao.repository.ReservationRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private EventConflictRepository eventConflictRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public Optional<Event> getEventById(Long id) {
        return eventRepository.findById(id);
    }

    public Event createEvent(Event event) {
        // Check for conflicts before saving

         Event savedEvent =  eventRepository.save(event);
        checkForConflicts(savedEvent);
        return savedEvent;
    }

    public Event updateEvent(Long id, Event eventDetails) {
        Optional<Event> optionalEvent = eventRepository.findById(id);
        if (optionalEvent.isPresent()) {
            Event event = optionalEvent.get();
            event.setTitle(eventDetails.getTitle());
            event.setDescription(eventDetails.getDescription());
            event.setStartDateTime(eventDetails.getStartDateTime());
            event.setEndDateTime(eventDetails.getEndDateTime());
            event.setLocation(eventDetails.getLocation());
            event.setCategory(eventDetails.getCategory());
            event.setCapacity(eventDetails.getCapacity());
            event.setPrice(eventDetails.getPrice());

            // Recheck for conflicts after update
            checkForConflicts(event);

            return eventRepository.save(event);
        }
        return null;
    }

    public void deleteEvent(Long id) {
        eventRepository.deleteById(id);
    }

    public List<Event> getEventsByCategory(EventCategory category) {
        return eventRepository.findByCategory(category);
    }

    public List<Event> getUpcomingEvents() {
        return eventRepository.findByStartDateTimeAfter(LocalDateTime.now());
    }

    public List<Event> searchEvents(String keyword) {
        return eventRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword);
    }

    public int getAvailableSeats(Long eventId) {
        Optional<Event> optionalEvent = eventRepository.findById(eventId);
        if (optionalEvent.isPresent()) {
            Event event = optionalEvent.get();
            int reservedSeats = getReservedSeatsCount(eventId);
            return event.getCapacity() - reservedSeats;
        }
        return 0;
    }

    public int getReservedSeatsCount(Long eventId) {
        List<Reservation> confirmedReservations = reservationRepository.findByEventIdAndStatus(eventId, ReservationStatus.CONFIRMED);
        return confirmedReservations.stream().mapToInt(Reservation::getNumberOfSeats).sum();
    }

    private void checkForConflicts(Event event) {
        List<Event> conflictingEvents = eventRepository.findConflictingEvents(
                event.getStartDateTime(), event.getEndDateTime(), event.getLocation());

        if (!conflictingEvents.isEmpty()) {
            for (Event conflictingEvent : conflictingEvents) {
                if (!conflictingEvent.getId().equals(event.getId())) {
                    EventConflict conflict = new EventConflict();
                    conflict.setEvent(event);
                    conflict.setConflictingEvent(conflictingEvent);
                    conflict.setConflictType("SCHEDULE");
                    conflict.setSeverity("HIGH");
                    conflict.setDetectedAt(LocalDateTime.now());
                    conflict.setSuggestedSolution("Consider changing the date or time to avoid overlap");

                    eventConflictRepository.save(conflict);
                }
            }
        }
    }

    public List<EventConflict> getEventConflicts(Long eventId) {
        return eventConflictRepository.findByEventId(eventId);
    }

    public List<EventConflict> getEventAllConflicts() {
        return eventConflictRepository.findAll();
    }
}
