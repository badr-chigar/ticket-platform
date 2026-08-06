package ma.badrchigar.ticketplatform.config;

import ma.badrchigar.ticketplatform.model.User;
import ma.badrchigar.ticketplatform.repository.UserRepository;
import ma.badrchigar.ticketplatform.service.AccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class AccountCleanupScheduler {

    private static final Logger log = LoggerFactory.getLogger(AccountCleanupScheduler.class);

    private final UserRepository userRepository;
    private final AccountService accountService;

    public AccountCleanupScheduler(UserRepository userRepository, AccountService accountService) {
        this.userRepository = userRepository;
        this.accountService = accountService;
    }

    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void deleteExpiredAccounts() {
        for (User user : userRepository.findByExpiresAtBefore(Instant.now())) {
            log.info("Suppression automatique du compte expire : {}", user.getUsername());
            accountService.deleteAccount(user);
        }
    }
}
