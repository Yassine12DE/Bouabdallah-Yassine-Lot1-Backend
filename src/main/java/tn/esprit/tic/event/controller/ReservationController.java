package tn.esprit.tic.event.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.tic.event.dao.entity.Reservation;
import tn.esprit.tic.event.dao.entity.enums.ReservationStatus;
import tn.esprit.tic.event.service.ReservationService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @GetMapping
    public ResponseEntity<List<Reservation>> getAllReservations() {
        List<Reservation> reservations = reservationService.getAllReservations();
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getReservationById(@PathVariable Long id) {
        Optional<Reservation> reservation = reservationService.getReservationById(id);
        return reservation.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/userAndEvent/{userId}/{eventId}")
    public ResponseEntity<Reservation> getReservationByUserIdAndEventId(@PathVariable("userId") Integer userId, @PathVariable("eventId")Long eventId) {
        Optional<Reservation> reservation = reservationService.getReservationByUserIdAndEventId(userId,eventId);
        return reservation.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Reservation>> getReservationsByUserId(@PathVariable Long userId) {
        List<Reservation> reservations = reservationService.getReservationsByUserId(userId);
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<Reservation>> getReservationsByEventId(@PathVariable Long eventId) {
        List<Reservation> reservations = reservationService.getReservationsByEventId(eventId);
        return ResponseEntity.ok(reservations);
    }

    @PostMapping
    public ResponseEntity<Reservation> createReservation(
            @RequestParam Integer userId,
            @RequestParam Long eventId,
            @RequestParam int numberOfSeats) throws Exception {
        Reservation reservation = reservationService.createReservation(userId, eventId, numberOfSeats);
        if (reservation != null) {
            return ResponseEntity.ok(reservation);
        }
        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/group")
    public ResponseEntity<Reservation> createGroupReservation(
            @RequestParam Integer userId,
            @RequestParam Long eventId,
            @RequestParam int numberOfSeats,
            @RequestParam List<String> guestNames,
            @RequestParam List<String> guestEmails) throws Exception {
        Reservation reservation = reservationService.createGroupReservation(
                userId, eventId, numberOfSeats, guestNames, guestEmails);
        if (reservation != null) {
            return ResponseEntity.ok(reservation);
        }
        return ResponseEntity.badRequest().build();
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Reservation> updateReservationStatus(
            @PathVariable Long id,
            @RequestParam ReservationStatus status) {
        Reservation reservation = reservationService.updateReservationStatus(id, status);
        if (reservation != null) {
            return ResponseEntity.ok(reservation);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) throws Exception {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/event/{eventId}/reserved-seats")
    public ResponseEntity<Integer> getReservedSeatsCount(@PathVariable Long eventId) {
        int count = reservationService.getReservedSeatsCount(eventId);
        return ResponseEntity.ok(count);
    }
}