package ma.badrchigar.ticketplatform.repository;

import ma.badrchigar.ticketplatform.model.ChatGroup;
import ma.badrchigar.ticketplatform.model.Ticket;
import ma.badrchigar.ticketplatform.model.TicketPriority;
import ma.badrchigar.ticketplatform.model.TicketStatus;
import ma.badrchigar.ticketplatform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long>, JpaSpecificationExecutor<Ticket> {
    List<Ticket> findByCreatedBy(User createdBy);
    List<Ticket> findByAssignedTo(User assignedTo);
    List<Ticket> findByGroup(ChatGroup group);
    long countByStatus(TicketStatus status);
    long countByPriority(TicketPriority priority);
}
