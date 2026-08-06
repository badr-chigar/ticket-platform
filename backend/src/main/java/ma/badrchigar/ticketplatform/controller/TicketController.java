package ma.badrchigar.ticketplatform.controller;

import jakarta.validation.Valid;
import ma.badrchigar.ticketplatform.dto.ticket.AssignRequest;
import ma.badrchigar.ticketplatform.dto.ticket.StatusUpdateRequest;
import ma.badrchigar.ticketplatform.dto.ticket.TicketRequest;
import ma.badrchigar.ticketplatform.dto.ticket.TicketResponse;
import ma.badrchigar.ticketplatform.model.Ticket;
import ma.badrchigar.ticketplatform.model.TicketPriority;
import ma.badrchigar.ticketplatform.model.TicketStatus;
import ma.badrchigar.ticketplatform.security.AppUserDetails;
import ma.badrchigar.ticketplatform.service.TicketService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    public List<TicketResponse> list(@AuthenticationPrincipal AppUserDetails principal,
                                      @RequestParam(required = false) TicketStatus status,
                                      @RequestParam(required = false) TicketPriority priority,
                                      @RequestParam(required = false) Long groupId) {
        return ticketService.list(principal.getUser(), status, priority, groupId).stream()
                .map(TicketResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public TicketResponse get(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) {
        return TicketResponse.from(ticketService.get(id, principal.getUser()));
    }

    @PostMapping
    public ResponseEntity<TicketResponse> create(@Valid @RequestBody TicketRequest request,
                                                  @AuthenticationPrincipal AppUserDetails principal) {
        Ticket ticket = ticketService.create(request, principal.getUser());
        return ResponseEntity.status(HttpStatus.CREATED).body(TicketResponse.from(ticket));
    }

    @PutMapping("/{id}")
    public TicketResponse update(@PathVariable Long id, @Valid @RequestBody TicketRequest request,
                                  @AuthenticationPrincipal AppUserDetails principal) {
        return TicketResponse.from(ticketService.update(id, request, principal.getUser()));
    }

    @PatchMapping("/{id}/status")
    public TicketResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request,
                                        @AuthenticationPrincipal AppUserDetails principal) {
        return TicketResponse.from(ticketService.updateStatus(id, request.status(), principal.getUser()));
    }

    @PatchMapping("/{id}/assign")
    public TicketResponse assign(@PathVariable Long id, @RequestBody AssignRequest request,
                                  @AuthenticationPrincipal AppUserDetails principal) {
        return TicketResponse.from(ticketService.assign(id, request.assignedToUserId(), principal.getUser()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) {
        ticketService.delete(id, principal.getUser());
        return ResponseEntity.noContent().build();
    }
}
