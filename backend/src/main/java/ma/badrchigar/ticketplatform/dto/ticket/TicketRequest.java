package ma.badrchigar.ticketplatform.dto.ticket;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ma.badrchigar.ticketplatform.model.TicketPriority;

public record TicketRequest(
        @NotBlank String title,
        String description,
        @NotNull TicketPriority priority,
        String category,
        Long groupId
) {
}
