package ma.badrchigar.ticketplatform.repository;

import ma.badrchigar.ticketplatform.model.ChatGroup;
import ma.badrchigar.ticketplatform.model.GroupMembership;
import ma.badrchigar.ticketplatform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GroupMembershipRepository extends JpaRepository<GroupMembership, Long> {
    List<GroupMembership> findByUser(User user);
    List<GroupMembership> findByGroup(ChatGroup group);
    Optional<GroupMembership> findByGroupAndUser(ChatGroup group, User user);
    boolean existsByGroupAndUser(ChatGroup group, User user);
    void deleteByUser(User user);
    void deleteByGroup(ChatGroup group);
}
