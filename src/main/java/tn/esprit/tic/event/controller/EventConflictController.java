package tn.esprit.tic.event.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.tic.event.dao.entity.Event;
import tn.esprit.tic.event.dao.entity.EventConflict;
import tn.esprit.tic.event.service.EventService;

import java.util.List;

@RestController
@RequestMapping("event-conflicts")
public class EventConflictController {

    @Autowired
    private EventService eventService;


    @GetMapping
    public ResponseEntity<List<EventConflict>> getAllEventsConflict() {
        List<EventConflict> eventConflict = eventService.getEventAllConflicts();
        return ResponseEntity.ok(eventConflict);
    }
}
