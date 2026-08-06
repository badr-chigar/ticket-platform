package ma.badrchigar.ticketplatform.repository;

import ma.badrchigar.ticketplatform.model.ChatGroup;
import ma.badrchigar.ticketplatform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChatGroupRepository extends JpaRepository<ChatGroup, Long> {
    Optional<ChatGroup> findByInviteCode(String inviteCode);
    boolean existsByInviteCode(String inviteCode);
    long countByCreatedBy(User createdBy);
    List<ChatGroup> findByCreatedBy(User createdBy);
}
