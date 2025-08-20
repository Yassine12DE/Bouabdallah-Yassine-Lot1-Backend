package tn.esprit.tic.event.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.tic.event.dao.entity.GroupReservation;

public interface GroupReservationRepository extends JpaRepository<GroupReservation,Long> {
}
