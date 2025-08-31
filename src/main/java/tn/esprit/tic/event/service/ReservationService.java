package tn.esprit.tic.event.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tic.event.dao.entity.*;
import tn.esprit.tic.event.dao.entity.enums.ReservationStatus;
import tn.esprit.tic.event.dao.entity.enums.WaitlistStatus;
import tn.esprit.tic.event.dao.repository.GroupReservationRepository;
import tn.esprit.tic.event.dao.repository.ReservationRepository;
import tn.esprit.tic.event.dao.repository.WaitlistRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private WaitlistRepository waitlistRepository;

    @Autowired
    private GroupReservationRepository groupReservationRepository;

    @Autowired
    private EventService eventService;

    @Autowired
    private UserService userService;

    @Autowired
    private LoyaltyBadgeService loyaltyBadgeService;

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    public Optional<Reservation> getReservationById(Long id) {
        return reservationRepository.findById(id);
    }

    public Optional<Reservation> getReservationByUserIdAndEventId(Integer userId,Long eventId) {
        return reservationRepository.findByUserIdAndEventId(userId,eventId);
    }

    public List<Reservation> getReservationsByUserId(Long userId) {
        return reservationRepository.findByUserId(userId);
    }

    public List<Reservation> getReservationsByEventId(Long eventId) {
        return reservationRepository.findByEventId(eventId);
    }

    @Transactional
    public Reservation createReservation(Integer userId, Long eventId, int numberOfSeats) throws Exception {
        Optional<User> optionalUser = Optional.ofNullable(userService.getUserById(userId));
        Optional<Event> optionalEvent = eventService.getEventById(eventId);

        if (optionalUser.isPresent() && optionalEvent.isPresent()) {
            User user = optionalUser.get();
            Event event = optionalEvent.get();

            int availableSeats = eventService.getAvailableSeats(eventId);

            Reservation reservation = new Reservation();
            reservation.setUser(user);
            reservation.setEvent(event);
            reservation.setReservationDate(LocalDateTime.now());
            reservation.setNumberOfSeats(numberOfSeats);

            if (availableSeats >= numberOfSeats) {
                reservation.setStatus(ReservationStatus.CONFIRMED);
                Reservation savedReservation = reservationRepository.save(reservation);
                event.setAvailableSeats(event.getAvailableSeats()-numberOfSeats);
                eventService.updateEvent(eventId,event);
                // Update loyalty points
                loyaltyBadgeService.addPoints(Long.valueOf(userId), numberOfSeats * 10);

                return savedReservation;
            } else {
                reservation.setStatus(ReservationStatus.WAITLIST);
                Reservation savedReservation = reservationRepository.save(reservation);

                // Add to waitlist
                addToWaitlist(user, event, numberOfSeats);

                return savedReservation;
            }
        }
        return null;
    }

    @Transactional
    public Reservation createGroupReservation(Integer userId, Long eventId, int numberOfSeats, List<String> guestNames, List<String> guestEmails) throws Exception {
        Reservation reservation = createReservation(userId, eventId, numberOfSeats);

        if (reservation != null && reservation.getStatus() == ReservationStatus.CONFIRMED) {
            reservation.setIsGroupReservation(true);

            // Save group members
            for (int i = 0; i < guestNames.size() && i < numberOfSeats - 1; i++) {
                GroupReservation groupMember = new GroupReservation();
                groupMember.setReservation(reservation);
                groupMember.setGuestName(guestNames.get(i));
                groupMember.setGuestEmail(guestEmails.get(i));
                groupReservationRepository.save(groupMember);
            }

            return reservationRepository.save(reservation);
        }
        return reservation;
    }

    public Reservation updateReservationStatus(Long id, ReservationStatus status) {
        Optional<Reservation> optionalReservation = reservationRepository.findById(id);
        if (optionalReservation.isPresent()) {
            Reservation reservation = optionalReservation.get();
            reservation.setStatus(status);
            return reservationRepository.save(reservation);
        }
        return null;
    }

    public void cancelReservation(Long id) throws Exception {
        Optional<Reservation> optionalReservation = reservationRepository.findById(id);
        if (optionalReservation.isPresent()) {
            Reservation reservation = optionalReservation.get();
            reservation.setStatus(ReservationStatus.CANCELLED);
            reservationRepository.save(reservation);

            // If this was a confirmed reservation, process waitlist
            if (reservation.getStatus() == ReservationStatus.CONFIRMED) {
                processWaitlist(reservation.getEvent());
            }
        }
    }

    public int getReservedSeatsCount(Long eventId) {
        List<Reservation> confirmedReservations = reservationRepository.findByEventIdAndStatus(eventId, ReservationStatus.CONFIRMED);
        return confirmedReservations.stream().mapToInt(Reservation::getNumberOfSeats).sum();
    }

    private void addToWaitlist(User user, Event event, int numberOfSeats) {
        Waitlist waitlist = new Waitlist();
        waitlist.setUser(user);
        waitlist.setEvent(event);
        waitlist.setJoinDate(LocalDateTime.now());
        waitlist.setStatus(WaitlistStatus.ACTIVE);

        // Calculate position based on existing waitlist entries
        int position = waitlistRepository.countByEventId(event.getId()) + 1;
        waitlist.setPosition(position);

        waitlistRepository.save(waitlist);
    }

    private void processWaitlist(Event event) throws Exception {
        List<Waitlist> waitlistEntries = waitlistRepository.findByEventIdOrderByPositionAsc(event.getId());
        int availableSeats = eventService.getAvailableSeats(event.getId());

        for (Waitlist waitlist : waitlistEntries) {
            if (availableSeats <= 0) break;

            // Try to convert waitlist to reservation
            Optional<Reservation> optionalReservation = reservationRepository.findByUserIdAndEventId(waitlist.getUser().getId(), event.getId());
            if (optionalReservation.isPresent()) {
                Reservation reservation = optionalReservation.get();
                if (reservation.getStatus() == ReservationStatus.WAITLIST) {
                    reservation.setStatus(ReservationStatus.CONFIRMED);
                    reservationRepository.save(reservation);

                    waitlist.setStatus(WaitlistStatus.CONVERTED);
                    waitlistRepository.save(waitlist);

                    availableSeats -= reservation.getNumberOfSeats();

                    // Update loyalty points
                    loyaltyBadgeService.addPoints(Long.valueOf(waitlist.getUser().getId()), reservation.getNumberOfSeats() * 10);
                }
            }
        }
    }
}