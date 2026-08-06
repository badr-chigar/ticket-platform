package ma.badrchigar.ticketplatform.repository;

import ma.badrchigar.ticketplatform.model.Comment;
import ma.badrchigar.ticketplatform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByTicketIdOrderByCreatedAtAsc(Long ticketId);
    void deleteByTicket_CreatedBy(User user);
    void deleteByAuthor(User user);
}
