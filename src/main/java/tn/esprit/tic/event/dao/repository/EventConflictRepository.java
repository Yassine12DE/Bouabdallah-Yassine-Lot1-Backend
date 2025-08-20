package tn.esprit.tic.event.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.tic.event.dao.entity.EventConflict;

import java.util.List;

public interface EventConflictRepository extends JpaRepository<EventConflict,Long> {
    List<EventConflict> findByEventId(Long eventId);
}
