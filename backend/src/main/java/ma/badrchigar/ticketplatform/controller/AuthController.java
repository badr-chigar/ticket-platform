package ma.badrchigar.ticketplatform.controller;

import jakarta.validation.Valid;
import ma.badrchigar.ticketplatform.dto.auth.*;
import ma.badrchigar.ticketplatform.exception.ApiException;
import ma.badrchigar.ticketplatform.model.Role;
import ma.badrchigar.ticketplatform.model.User;
import ma.badrchigar.ticketplatform.repository.UserRepository;
import ma.badrchigar.ticketplatform.security.AppUserDetails;
import ma.badrchigar.ticketplatform.security.JwtService;
import ma.badrchigar.ticketplatform.service.OtpService;
import ma.badrchigar.ticketplatform.service.SmtpEmailService;
import ma.badrchigar.ticketplatform.service.TagGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final OtpService otpService;
    private final SmtpEmailService smtpEmailService;
    private final TagGenerator tagGenerator;

    @Value("${app.account.ttl-hours}")
    private long accountTtlHours;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.fixed-otp-code:}")
    private String adminFixedOtpCode;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder,
                           JwtService jwtService, AuthenticationManager authenticationManager,
                           OtpService otpService, SmtpEmailService smtpEmailService,
                           TagGenerator tagGenerator) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.otpService = otpService;
        this.smtpEmailService = smtpEmailService;
        this.tagGenerator = tagGenerator;
    }

    @PostMapping("/register")
    @Transactional
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ApiException(HttpStatus.CONFLICT, "Ce nom d'utilisateur est deja pris");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Cet email est deja utilise");
        }

        User user = User.builder()
                .username(request.username())
                .tag(tagGenerator.generateUnique())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .emailVerified(false)
                .build();

        String code = otpService.generateAndAssign(user);
        userRepository.save(user);
        smtpEmailService.sendOtpEmail(user.getEmail(), code);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new RegisterResponse("Compte cree. Un code de verification a ete envoye par email.", user.getEmail()));
    }

    @PostMapping("/verify-otp")
    @Transactional
    public ResponseEntity<AuthResponse> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Compte introuvable"));

        if (user.isEmailVerified()) {
            throw new ApiException(HttpStatus.CONFLICT, "Ce compte est deja verifie");
        }
        if (!otpService.isValid(user, request.code())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Code invalide ou expire");
        }

        user.setEmailVerified(true);
        user.setExpiresAt(Instant.now().plus(accountTtlHours, ChronoUnit.HOURS));
        otpService.clear(user);
        userRepository.save(user);

        return ResponseEntity.ok(buildAuthResponse(user));
    }

    @PostMapping("/resend-otp")
    @Transactional
    public ResponseEntity<RegisterResponse> resendOtp(@Valid @RequestBody ResendOtpRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Compte introuvable"));

        if (user.isEmailVerified()) {
            throw new ApiException(HttpStatus.CONFLICT, "Ce compte est deja verifie");
        }

        String code = otpService.generateAndAssign(user);
        userRepository.save(user);
        smtpEmailService.sendOtpEmail(user.getEmail(), code);

        return ResponseEntity.ok(new RegisterResponse("Nouveau code envoye par email.", user.getEmail()));
    }

    @PostMapping("/resend-login-otp")
    @Transactional
    public ResponseEntity<RegisterResponse> resendLoginOtp(@Valid @RequestBody ResendOtpRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Compte introuvable"));

        if (!user.isEmailVerified()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Veuillez d'abord verifier votre email avec le code OTP recu");
        }

        if (!adminFixedOtpCode.isBlank() && adminEmail.equalsIgnoreCase(user.getEmail())) {
            otpService.assignFixed(user, adminFixedOtpCode);
            userRepository.save(user);
            return ResponseEntity.ok(new RegisterResponse("Code de connexion requis.", user.getEmail()));
        }

        String code = otpService.generateAndAssign(user);
        userRepository.save(user);
        smtpEmailService.sendLoginOtpEmail(user.getEmail(), code);

        return ResponseEntity.ok(new RegisterResponse("Nouveau code de connexion envoye par email.", user.getEmail()));
    }

    @PostMapping("/forgot-password")
    @Transactional
    public ResponseEntity<RegisterResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(user -> {
            String code = otpService.generateAndAssign(user);
            userRepository.save(user);
            smtpEmailService.sendPasswordResetEmail(user.getEmail(), code);
        });
        // Message generique dans tous les cas (evite de reveler si l'email existe)
        return ResponseEntity.ok(new RegisterResponse(
                "Si un compte existe avec cet email, un code de reinitialisation vient d'etre envoye.", request.email()));
    }

    @PostMapping("/reset-password")
    @Transactional
    public ResponseEntity<AuthResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Compte introuvable"));

        if (!otpService.isValid(user, request.code())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Code invalide ou expire");
        }

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        user.setEmailVerified(true);
        otpService.clear(user);
        userRepository.save(user);

        return ResponseEntity.ok(buildAuthResponse(user));
    }

    @PostMapping("/login")
    @Transactional
    public ResponseEntity<RegisterResponse> login(@Valid @RequestBody LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Identifiants invalides"));

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), request.password())
        );

        if (!user.isEmailVerified()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Veuillez d'abord verifier votre email avec le code OTP recu");
        }

        if (!adminFixedOtpCode.isBlank() && adminEmail.equalsIgnoreCase(user.getEmail())) {
            otpService.assignFixed(user, adminFixedOtpCode);
            userRepository.save(user);
            return ResponseEntity.ok(new RegisterResponse("Code de connexion requis.", user.getEmail()));
        }

        String code = otpService.generateAndAssign(user);
        userRepository.save(user);
        smtpEmailService.sendLoginOtpEmail(user.getEmail(), code);

        return ResponseEntity.ok(new RegisterResponse("Un code de connexion a ete envoye par email.", user.getEmail()));
    }

    @PostMapping("/login-verify-otp")
    @Transactional
    public ResponseEntity<AuthResponse> loginVerifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Compte introuvable"));

        if (!otpService.isValid(user, request.code())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Code invalide ou expire");
        }

        otpService.clear(user);
        userRepository.save(user);

        return ResponseEntity.ok(buildAuthResponse(user));
    }

    private AuthResponse buildAuthResponse(User user) {
        AppUserDetails userDetails = new AppUserDetails(user);
        String token = jwtService.generateToken(userDetails, Map.of("role", user.getRole().name(), "userId", user.getId()));
        return new AuthResponse(token, user.getId(), user.getUsername(), user.getTag(), user.getRole(), user.getExpiresAt());
    }
}
