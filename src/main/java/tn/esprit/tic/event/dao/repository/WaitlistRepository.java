package tn.esprit.tic.event.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.tic.event.dao.entity.Waitlist;

import java.util.List;

public interface WaitlistRepository extends JpaRepository<Waitlist,Long> {
    int countByEventId(Long id);

    List<Waitlist> findByEventIdOrderByPositionAsc(Long id);
}
