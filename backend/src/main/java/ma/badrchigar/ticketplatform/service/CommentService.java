package ma.badrchigar.ticketplatform.service;

import ma.badrchigar.ticketplatform.model.Comment;
import ma.badrchigar.ticketplatform.model.Ticket;
import ma.badrchigar.ticketplatform.model.User;
import ma.badrchigar.ticketplatform.repository.CommentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final TicketService ticketService;

    public CommentService(CommentRepository commentRepository, TicketService ticketService) {
        this.commentRepository = commentRepository;
        this.ticketService = ticketService;
    }

    public List<Comment> list(Long ticketId, User currentUser) {
        ticketService.get(ticketId, currentUser); // verifie la visibilite du ticket
        return commentRepository.findByTicketIdOrderByCreatedAtAsc(ticketId);
    }

    @Transactional
    public Comment add(Long ticketId, String content, User currentUser) {
        Ticket ticket = ticketService.get(ticketId, currentUser);
        Comment comment = Comment.builder()
                .ticket(ticket)
                .author(currentUser)
                .content(content)
                .build();
        return commentRepository.save(comment);
    }
}
