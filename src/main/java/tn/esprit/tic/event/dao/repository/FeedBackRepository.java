package tn.esprit.tic.event.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.tic.event.dao.entity.Feedback;

import java.util.List;

public interface FeedBackRepository extends JpaRepository<Feedback,Long> {
    List<Feedback> findByEventId(Long eventId);

    List<Feedback> findByUserId(Long userId);

    int countByEventId(Long eventId);
}
