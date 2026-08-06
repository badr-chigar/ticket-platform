package ma.badrchigar.ticketplatform.service;

import ma.badrchigar.ticketplatform.model.ChatGroup;
import ma.badrchigar.ticketplatform.model.Ticket;
import ma.badrchigar.ticketplatform.model.User;
import ma.badrchigar.ticketplatform.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final CommentRepository commentRepository;
    private final ChatGroupRepository chatGroupRepository;
    private final GroupMembershipRepository membershipRepository;
    private final GroupMessageRepository groupMessageRepository;

    public AccountService(UserRepository userRepository, TicketRepository ticketRepository,
                           CommentRepository commentRepository, ChatGroupRepository chatGroupRepository,
                           GroupMembershipRepository membershipRepository, GroupMessageRepository groupMessageRepository) {
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.commentRepository = commentRepository;
        this.chatGroupRepository = chatGroupRepository;
        this.membershipRepository = membershipRepository;
        this.groupMessageRepository = groupMessageRepository;
    }

    /**
     * Supprime completement un compte et toutes ses donnees (tickets crees, commentaires,
     * groupes possedes et leurs messages/fichiers). Utilise par la suppression manuelle
     * ("Terminer mon experience") et par le nettoyage automatique des comptes expires.
     */
    @Transactional
    public void deleteAccount(User user) {
        // --- Groupes possedes : suppression complete (membres, messages, fichiers) ---
        for (ChatGroup group : chatGroupRepository.findByCreatedBy(user)) {
            deleteGroupCompletely(group);
        }
        // --- Groupes rejoints (pas possedes) : on retire simplement l'utilisateur ---
        membershipRepository.deleteByUser(user);

        // --- Tickets / commentaires ---
        commentRepository.deleteByTicket_CreatedBy(user);
        commentRepository.deleteByAuthor(user);

        for (Ticket assigned : ticketRepository.findByAssignedTo(user)) {
            if (!assigned.getCreatedBy().getId().equals(user.getId())) {
                assigned.setAssignedTo(null);
                ticketRepository.save(assigned);
            }
        }
        ticketRepository.deleteAll(ticketRepository.findByCreatedBy(user));

        userRepository.delete(user);
    }

    private void deleteGroupCompletely(ChatGroup group) {
        for (Ticket ticket : ticketRepository.findByGroup(group)) {
            ticket.setGroup(null);
            ticketRepository.save(ticket);
        }
        groupMessageRepository.findByGroupOrderByCreatedAtAsc(group).forEach(message -> {
            if (message.getAttachmentPath() != null) {
                try {
                    Files.deleteIfExists(Path.of(message.getAttachmentPath()));
                } catch (IOException ex) {
                    log.warn("Impossible de supprimer la piece jointe {} : {}", message.getAttachmentPath(), ex.getMessage());
                }
            }
        });
        groupMessageRepository.deleteByGroup(group);
        membershipRepository.deleteByGroup(group);
        deleteGroupUploadDir(group.getId());
        chatGroupRepository.delete(group);
    }

    private void deleteGroupUploadDir(Long groupId) {
        try {
            Path dir = Path.of("./data/uploads", String.valueOf(groupId));
            if (Files.exists(dir)) {
                Files.walk(dir)
                        .sorted(Comparator.reverseOrder())
                        .forEach(p -> {
                            try {
                                Files.deleteIfExists(p);
                            } catch (IOException ignored) {
                            }
                        });
            }
        } catch (IOException ignored) {
        }
    }
}
