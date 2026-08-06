package ma.badrchigar.ticketplatform.dto.ticket;

import ma.badrchigar.ticketplatform.model.Ticket;
import ma.badrchigar.ticketplatform.model.TicketPriority;
import ma.badrchigar.ticketplatform.model.TicketStatus;

import java.time.Instant;

public record TicketResponse(
        Long id,
        String title,
        String description,
        TicketStatus status,
        TicketPriority priority,
        String category,
        Long createdById,
        String createdByUsername,
        Long assignedToId,
        String assignedToUsername,
        Long groupId,
        String groupName,
        Instant createdAt,
        Instant updatedAt
) {
    public static TicketResponse from(Ticket t) {
        return new TicketResponse(
                t.getId(),
                t.getTitle(),
                t.getDescription(),
                t.getStatus(),
                t.getPriority(),
                t.getCategory(),
                t.getCreatedBy() != null ? t.getCreatedBy().getId() : null,
                t.getCreatedBy() != null ? t.getCreatedBy().getUsername() : null,
                t.getAssignedTo() != null ? t.getAssignedTo().getId() : null,
                t.getAssignedTo() != null ? t.getAssignedTo().getUsername() : null,
                t.getGroup() != null ? t.getGroup().getId() : null,
                t.getGroup() != null ? t.getGroup().getName() : null,
                t.getCreatedAt(),
                t.getUpdatedAt()
        );
    }
}
