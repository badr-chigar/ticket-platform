package ma.badrchigar.ticketplatform.service;

import ma.badrchigar.ticketplatform.exception.ApiException;
import ma.badrchigar.ticketplatform.model.ChatGroup;
import ma.badrchigar.ticketplatform.model.GroupMembership;
import ma.badrchigar.ticketplatform.model.User;
import ma.badrchigar.ticketplatform.repository.ChatGroupRepository;
import ma.badrchigar.ticketplatform.repository.GroupMembershipRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;

@Service
public class GroupService {

    private static final int MAX_GROUPS_PER_USER = 2;
    private static final String CODE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 6;
    private final SecureRandom random = new SecureRandom();

    private final ChatGroupRepository chatGroupRepository;
    private final GroupMembershipRepository membershipRepository;

    public GroupService(ChatGroupRepository chatGroupRepository, GroupMembershipRepository membershipRepository) {
        this.chatGroupRepository = chatGroupRepository;
        this.membershipRepository = membershipRepository;
    }

    @Transactional
    public ChatGroup create(String name, User creator) {
        if (chatGroupRepository.countByCreatedBy(creator) >= MAX_GROUPS_PER_USER) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Vous ne pouvez créer que " + MAX_GROUPS_PER_USER + " groupes, vous avez atteint la limite autorisée.");
        }

        ChatGroup group = ChatGroup.builder()
                .name(name)
                .inviteCode(generateUniqueCode())
                .createdBy(creator)
                .build();
        group = chatGroupRepository.save(group);

        membershipRepository.save(GroupMembership.builder().group(group).user(creator).build());
        return group;
    }

    @Transactional
    public ChatGroup joinByCode(String code, User user) {
        ChatGroup group = chatGroupRepository.findByInviteCode(code.trim().toUpperCase())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Code d'invitation invalide"));

        if (!membershipRepository.existsByGroupAndUser(group, user)) {
            membershipRepository.save(GroupMembership.builder().group(group).user(user).build());
        }
        return group;
    }

    public List<ChatGroup> listForUser(User user) {
        return membershipRepository.findByUser(user).stream().map(GroupMembership::getGroup).toList();
    }

    public ChatGroup get(Long id, User user) {
        ChatGroup group = chatGroupRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Groupe introuvable"));
        assertMember(group, user);
        return group;
    }

    public void assertMember(ChatGroup group, User user) {
        if (!membershipRepository.existsByGroupAndUser(group, user)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Vous n'êtes pas membre de ce groupe");
        }
    }

    private String generateUniqueCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder(CODE_LENGTH);
            for (int i = 0; i < CODE_LENGTH; i++) {
                sb.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
            }
            code = sb.toString();
        } while (chatGroupRepository.existsByInviteCode(code));
        return code;
    }
}
