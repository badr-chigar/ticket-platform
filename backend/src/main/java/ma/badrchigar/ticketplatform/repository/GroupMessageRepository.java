package ma.badrchigar.ticketplatform.repository;

import ma.badrchigar.ticketplatform.model.ChatGroup;
import ma.badrchigar.ticketplatform.model.GroupMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupMessageRepository extends JpaRepository<GroupMessage, Long> {
    List<GroupMessage> findByGroupOrderByCreatedAtAsc(ChatGroup group);
    void deleteByGroup(ChatGroup group);
}
