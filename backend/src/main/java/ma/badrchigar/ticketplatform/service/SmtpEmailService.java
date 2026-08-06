package ma.badrchigar.ticketplatform.service;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class SmtpEmailService {

    private static final Logger log = LoggerFactory.getLogger(SmtpEmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.password:}")
    private String smtpPassword;

    @Value("${app.mail.from-name}")
    private String fromName;

    @Value("${app.mail.from-email}")
    private String fromEmail;

    public SmtpEmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOtpEmail(String toEmail, String otpCode) {
        String html = wrap(
                "Verifiez votre email",
                "Merci de rejoindre Ticket Platform. Utilisez le code ci-dessous pour activer votre compte.",
                otpCode
        );
        send(toEmail, "Votre code de verification", html, otpCode);
    }

    public void sendLoginOtpEmail(String toEmail, String otpCode) {
        String html = wrap(
                "Confirmez votre connexion",
                "Un code est necessaire pour finaliser votre connexion a Ticket Platform.",
                otpCode
        );
        send(toEmail, "Votre code de connexion", html, otpCode);
    }

    public void sendPasswordResetEmail(String toEmail, String otpCode) {
        String html = wrap(
                "Reinitialisez votre mot de passe",
                "Utilisez le code ci-dessous pour choisir un nouveau mot de passe. Si vous n'etes pas a l'origine de cette demande, ignorez cet email.",
                otpCode
        );
        send(toEmail, "Reinitialisation de votre mot de passe", html, otpCode);
    }

    private String wrap(String title, String intro, String otpCode) {
        return """
                <div style="background-color:#f4f6fb; padding:40px 16px; font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,Helvetica,Arial,sans-serif;">
                  <div style="max-width:480px; margin:0 auto; background:#ffffff; border-radius:16px; padding:40px 36px; box-shadow:0 4px 24px rgba(30,41,59,0.06);">
                    <div style="display:flex; align-items:center; gap:8px; margin-bottom:28px;">
                      <span style="font-size:22px; font-weight:700; color:#1e293b; letter-spacing:-0.02em;">🎫 Ticket Platform</span>
                    </div>
                    <h1 style="font-size:20px; font-weight:600; color:#0f172a; margin:0 0 12px;">%s</h1>
                    <p style="font-size:14px; line-height:1.6; color:#64748b; margin:0 0 28px;">%s</p>
                    <div style="background:#eef2ff; border-radius:12px; padding:20px; text-align:center; margin-bottom:24px;">
                      <span style="font-size:32px; font-weight:700; letter-spacing:8px; color:#4f46e5;">%s</span>
                    </div>
                    <p style="font-size:13px; color:#94a3b8; margin:0;">Ce code expire dans 10 minutes.</p>
                    <hr style="border:none; border-top:1px solid #e2e8f0; margin:28px 0 16px;" />
                    <p style="font-size:12px; color:#cbd5e1; margin:0;">Environnement de test &middot; Ticket Platform</p>
                  </div>
                </div>
                """.formatted(title, intro, otpCode);
    }

    private void send(String toEmail, String subject, String html, String code) {
        if (smtpPassword == null || smtpPassword.isBlank()) {
            log.warn("[MODE DEV - pas de cle SMTP configuree] Code pour {} : {}", toEmail, code);
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setFrom(fromEmail, fromName);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
        } catch (Exception ex) {
            log.error("Echec de l'envoi de l'email via SMTP a {} : {}", toEmail, ex.getMessage());
            log.warn("[FALLBACK] Code pour {} : {}", toEmail, code);
        }
    }
}
