package ma.badrchigar.ticketplatform.service;

import jakarta.persistence.criteria.Predicate;
import ma.badrchigar.ticketplatform.dto.ticket.TicketRequest;
import ma.badrchigar.ticketplatform.dto.ticket.TicketResponse;
import ma.badrchigar.ticketplatform.exception.ApiException;
import ma.badrchigar.ticketplatform.model.*;
import ma.badrchigar.ticketplatform.repository.ChatGroupRepository;
import ma.badrchigar.ticketplatform.repository.GroupMembershipRepository;
import ma.badrchigar.ticketplatform.repository.TicketRepository;
import ma.badrchigar.ticketplatform.repository.UserRepository;
import ma.badrchigar.ticketplatform.websocket.TicketEvent;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final ChatGroupRepository chatGroupRepository;
    private final GroupMembershipRepository membershipRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public TicketService(TicketRepository ticketRepository, UserRepository userRepository,
                          ChatGroupRepository chatGroupRepository, GroupMembershipRepository membershipRepository,
                          SimpMessagingTemplate messagingTemplate) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.chatGroupRepository = chatGroupRepository;
        this.membershipRepository = membershipRepository;
        this.messagingTemplate = messagingTemplate;
    }

    private void broadcast(String type, Ticket ticket) {
        messagingTemplate.convertAndSend("/topic/tickets", new TicketEvent(type, TicketResponse.from(ticket)));
    }

    public List<Ticket> list(User currentUser, TicketStatus status, TicketPriority priority, Long groupId) {
        List<Long> memberGroupIds = membershipRepository.findByUser(currentUser).stream()
                .map(m -> m.getGroup().getId())
                .toList();

        Specification<Ticket> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (currentUser.getRole() == Role.USER) {
                Predicate ownTickets = cb.equal(root.get("createdBy"), currentUser);
                Predicate groupTickets = memberGroupIds.isEmpty()
                        ? cb.disjunction()
                        : root.get("group").get("id").in(memberGroupIds);
                predicates.add(cb.or(ownTickets, groupTickets));
            }
            if (groupId != null) {
                predicates.add(cb.equal(root.get("group").get("id"), groupId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (priority != null) {
                predicates.add(cb.equal(root.get("priority"), priority));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return ticketRepository.findAll(spec);
    }

    public Ticket get(Long id, User currentUser) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Ticket introuvable"));
        assertVisible(ticket, currentUser);
        return ticket;
    }

    @Transactional
    public Ticket create(TicketRequest request, User currentUser) {
        ChatGroup group = resolveGroup(request.groupId(), currentUser);

        Ticket ticket = Ticket.builder()
                .title(request.title())
                .description(request.description())
                .priority(request.priority())
                .category(request.category())
                .status(TicketStatus.OPEN)
                .createdBy(currentUser)
                .group(group)
                .build();
        ticket = ticketRepository.save(ticket);
        broadcast("CREATED", ticket);
        return ticket;
    }

    @Transactional
    public Ticket update(Long id, TicketRequest request, User currentUser) {
        Ticket ticket = get(id, currentUser);
        ticket.setTitle(request.title());
        ticket.setDescription(request.description());
        ticket.setPriority(request.priority());
        ticket.setCategory(request.category());
        ticket.setGroup(resolveGroup(request.groupId(), currentUser));
        ticket = ticketRepository.save(ticket);
        broadcast("UPDATED", ticket);
        return ticket;
    }

    @Transactional
    public Ticket updateStatus(Long id, TicketStatus status, User currentUser) {
        Ticket ticket = get(id, currentUser);
        ticket.setStatus(status);
        ticket = ticketRepository.save(ticket);
        broadcast("STATUS_CHANGED", ticket);
        return ticket;
    }

    @Transactional
    public Ticket assign(Long id, Long assignedToUserId, User currentUser) {
        Ticket ticket = get(id, currentUser);
        if (assignedToUserId == null) {
            ticket.setAssignedTo(null);
        } else {
            User assignee = userRepository.findById(assignedToUserId)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Utilisateur assigne introuvable"));
            ticket.setAssignedTo(assignee);
        }
        ticket = ticketRepository.save(ticket);
        broadcast("ASSIGNED", ticket);
        return ticket;
    }

    @Transactional
    public void delete(Long id, User currentUser) {
        Ticket ticket = get(id, currentUser);
        boolean isOwner = ticket.getCreatedBy().getId().equals(currentUser.getId());
        if (currentUser.getRole() == Role.USER && !isOwner) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Action non autorisee");
        }
        ticketRepository.delete(ticket);
        broadcast("DELETED", ticket);
    }

    private ChatGroup resolveGroup(Long groupId, User currentUser) {
        if (groupId == null) {
            return null;
        }
        ChatGroup group = chatGroupRepository.findById(groupId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Groupe introuvable"));
        if (!membershipRepository.existsByGroupAndUser(group, currentUser)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Vous n'etes pas membre de ce groupe");
        }
        return group;
    }

    private void assertVisible(Ticket ticket, User currentUser) {
        if (currentUser.getRole() != Role.USER) {
            return;
        }
        boolean isOwner = ticket.getCreatedBy().getId().equals(currentUser.getId());
        boolean isGroupMember = ticket.getGroup() != null
                && membershipRepository.existsByGroupAndUser(ticket.getGroup(), currentUser);
        if (!isOwner && !isGroupMember) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Acces non autorise a ce ticket");
        }
    }
}
