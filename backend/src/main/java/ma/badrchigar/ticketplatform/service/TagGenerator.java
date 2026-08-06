package ma.badrchigar.ticketplatform.service;

import ma.badrchigar.ticketplatform.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class TagGenerator {

    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int LENGTH = 6;
    private final SecureRandom random = new SecureRandom();
    private final UserRepository userRepository;

    public TagGenerator(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public String generateUnique() {
        String tag;
        do {
            tag = randomTag();
        } while (userRepository.existsByTag(tag));
        return tag;
    }

    private String randomTag() {
        StringBuilder sb = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            sb.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        return sb.toString();
    }
}
