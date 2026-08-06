package ma.badrchigar.ticketplatform.service;

import ma.badrchigar.ticketplatform.model.User;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class OtpService {

    private static final int OTP_TTL_MINUTES = 10;
    private final SecureRandom random = new SecureRandom();

    public String generateAndAssign(User user) {
        String code = String.format("%06d", random.nextInt(1_000_000));
        user.setOtpCode(code);
        user.setOtpExpiresAt(Instant.now().plus(OTP_TTL_MINUTES, ChronoUnit.MINUTES));
        return code;
    }

    public String assignFixed(User user, String code) {
        user.setOtpCode(code);
        user.setOtpExpiresAt(Instant.now().plus(OTP_TTL_MINUTES, ChronoUnit.MINUTES));
        return code;
    }

    public boolean isValid(User user, String code) {
        return user.getOtpCode() != null
                && user.getOtpCode().equals(code)
                && user.getOtpExpiresAt() != null
                && user.getOtpExpiresAt().isAfter(Instant.now());
    }

    public void clear(User user) {
        user.setOtpCode(null);
        user.setOtpExpiresAt(null);
    }
}
