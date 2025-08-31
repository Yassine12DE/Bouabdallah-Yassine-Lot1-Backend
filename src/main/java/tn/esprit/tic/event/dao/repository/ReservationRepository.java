package tn.esprit.tic.event.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.tic.event.dao.entity.Reservation;
import tn.esprit.tic.event.dao.entity.enums.ReservationStatus;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation,Long> {
    List<Reservation> findByUserId(Long userId);
    List<Reservation> findByEventId(Long eventId);
    List<Reservation> findByEventIdAndStatus(Long eventId, ReservationStatus status);
    Optional<Reservation> findByUserIdAndEventId(Integer userId, Long eventId);

    List<Reservation> findByStatus(ReservationStatus reservationStatus);
}
