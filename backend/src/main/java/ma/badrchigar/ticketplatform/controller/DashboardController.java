package ma.badrchigar.ticketplatform.controller;

import ma.badrchigar.ticketplatform.dto.dashboard.DashboardStats;
import ma.badrchigar.ticketplatform.model.TicketPriority;
import ma.badrchigar.ticketplatform.model.TicketStatus;
import ma.badrchigar.ticketplatform.repository.TicketRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final TicketRepository ticketRepository;

    public DashboardController(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @GetMapping("/stats")
    public DashboardStats stats() {
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (TicketStatus status : TicketStatus.values()) {
            byStatus.put(status.name(), ticketRepository.countByStatus(status));
        }
        Map<String, Long> byPriority = new LinkedHashMap<>();
        for (TicketPriority priority : TicketPriority.values()) {
            byPriority.put(priority.name(), ticketRepository.countByPriority(priority));
        }
        return new DashboardStats(ticketRepository.count(), byStatus, byPriority);
    }
}
