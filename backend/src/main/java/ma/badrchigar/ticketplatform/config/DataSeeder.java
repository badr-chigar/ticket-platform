package ma.badrchigar.ticketplatform.config;

import ma.badrchigar.ticketplatform.model.*;
import ma.badrchigar.ticketplatform.repository.TicketRepository;
import ma.badrchigar.ticketplatform.repository.UserRepository;
import ma.badrchigar.ticketplatform.service.TagGenerator;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final PasswordEncoder passwordEncoder;
    private final TagGenerator tagGenerator;

    public DataSeeder(UserRepository userRepository, TicketRepository ticketRepository,
                       PasswordEncoder passwordEncoder, TagGenerator tagGenerator) {
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.passwordEncoder = passwordEncoder;
        this.tagGenerator = tagGenerator;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // deja seede (ou base existante) -> ne rien faire
        }

        User admin = save("admin", "admin@ticketplatform.local", Role.ADMIN);
        User agent = save("agent", "agent@ticketplatform.local", Role.AGENT);
        User user = save("demo", "demo@ticketplatform.local", Role.USER);

        seedTicket("Serveur de mail inaccessible", "Impossible d'envoyer/recevoir des emails depuis ce matin.",
                TicketPriority.URGENT, TicketStatus.OPEN, "Réseau", user, agent);
        seedTicket("Écran bleu récurrent", "Le poste de travail redémarre seul plusieurs fois par jour.",
                TicketPriority.HIGH, TicketStatus.IN_PROGRESS, "Matériel", user, agent);
        seedTicket("Demande d'accès VPN", "Nouveau collaborateur, besoin d'un accès VPN standard.",
                TicketPriority.MEDIUM, TicketStatus.RESOLVED, "Accès", user, admin);
        seedTicket("Licence Office expirée", "Le message d'activation Office apparaît au démarrage.",
                TicketPriority.LOW, TicketStatus.CLOSED, "Logiciel", user, null);
    }

    private User save(String username, String email, Role role) {
        User u = User.builder()
                .username(username)
                .tag(tagGenerator.generateUnique())
                .email(email)
                .password(passwordEncoder.encode("password123"))
                .role(role)
                .emailVerified(true)
                .expiresAt(null) // comptes demo permanents
                .build();
        return userRepository.save(u);
    }

    private void seedTicket(String title, String description, TicketPriority priority, TicketStatus status,
                             String category, User createdBy, User assignedTo) {
        Ticket ticket = Ticket.builder()
                .title(title)
                .description(description)
                .priority(priority)
                .status(status)
                .category(category)
                .createdBy(createdBy)
                .assignedTo(assignedTo)
                .build();
        ticketRepository.save(ticket);
    }
}
