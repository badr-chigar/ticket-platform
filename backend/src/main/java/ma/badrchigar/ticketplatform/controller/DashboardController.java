package ma.badrchigar.ticketplatform.controller;

import ma.badrchigar.ticketplatform.dto.dashboard.DashboardStats;
import ma.badrchigar.ticketplatform.model.Ticket;
import ma.badrchigar.ticketplatform.model.TicketPriority;
import ma.badrchigar.ticketplatform.model.TicketStatus;
import ma.badrchigar.ticketplatform.security.AppUserDetails;
import ma.badrchigar.ticketplatform.service.TicketService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final TicketService ticketService;

    public DashboardController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/stats")
    public DashboardStats stats(@AuthenticationPrincipal AppUserDetails principal) {
        // Reutilise les memes regles de visibilite que la liste des tickets :
        // un USER ne voit que ses propres tickets + ceux de ses groupes, ADMIN/AGENT voient tout.
        List<Ticket> visibleTickets = ticketService.list(principal.getUser(), null, null, null);

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (TicketStatus status : TicketStatus.values()) {
            byStatus.put(status.name(), visibleTickets.stream().filter(t -> t.getStatus() == status).count());
        }
        Map<String, Long> byPriority = new LinkedHashMap<>();
        for (TicketPriority priority : TicketPriority.values()) {
            byPriority.put(priority.name(), visibleTickets.stream().filter(t -> t.getPriority() == priority).count());
        }
        return new DashboardStats(visibleTickets.size(), byStatus, byPriority);
    }
}
