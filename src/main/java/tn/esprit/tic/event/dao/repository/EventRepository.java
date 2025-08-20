package tn.esprit.tic.event.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.tic.event.dao.entity.Event;
import tn.esprit.tic.event.dao.entity.enums.EventCategory;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends JpaRepository<Event,Long> {
    List<Event> findByCategory(EventCategory category);
    List<Event> findByStartDateTimeAfter(LocalDateTime dateTime);
    List<Event> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description);
    Long countByCategory(EventCategory category);

    @Query("SELECT e FROM Event e WHERE e.location = :location AND " +
            "((e.startDateTime BETWEEN :start AND :end) OR " +
            "(e.endDateTime BETWEEN :start AND :end) OR " +
            "(e.startDateTime <= :start AND e.endDateTime >= :end))")
    List<Event> findConflictingEvents(@Param("start") LocalDateTime start,
                                      @Param("end") LocalDateTime end,
                                      @Param("location") String location);
}
