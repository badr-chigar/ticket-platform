package ma.badrchigar.ticketplatform.dto.ticket;

import jakarta.validation.constraints.NotNull;
import ma.badrchigar.ticketplatform.model.TicketStatus;

public record StatusUpdateRequest(@NotNull TicketStatus status) {
}
