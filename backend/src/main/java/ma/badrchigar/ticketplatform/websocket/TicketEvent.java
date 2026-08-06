package ma.badrchigar.ticketplatform.websocket;

import ma.badrchigar.ticketplatform.dto.ticket.TicketResponse;

public record TicketEvent(
        String type, // CREATED, UPDATED, STATUS_CHANGED, ASSIGNED, DELETED
        TicketResponse ticket
) {
}
