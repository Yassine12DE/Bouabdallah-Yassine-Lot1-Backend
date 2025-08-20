package tn.esprit.tic.event.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.tic.event.service.StatisticsService;

import java.util.Map;

@RestController
@RequestMapping("statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/event/{eventId}")
    public ResponseEntity<Map<String, Object>> getEventStatistics(@PathVariable Long eventId) {
        Map<String, Object> stats = statisticsService.getEventStatistics(eventId);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/overall")
    public ResponseEntity<Map<String, Object>> getOverallStatistics() {
        Map<String, Object> stats = statisticsService.getOverallStatistics();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/financial")
    public ResponseEntity<Map<String, Object>> getFinancialStatistics() {
        Map<String, Object> stats = statisticsService.getFinancialStatistics();
        return ResponseEntity.ok(stats);
    }
}