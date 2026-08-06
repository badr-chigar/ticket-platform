# Ticket Platform

Plateforme de gestion de tickets IT/support — projet portfolio full stack, avec authentification renforcée (OTP par email à l'inscription **et** à chaque connexion), groupes de chat temps réel liés aux tickets, et comptes de test éphémères (auto-suppression 24h).

- **Backend** : Java 17, Spring Boot, Spring Security (JWT), Spring Data JPA, base H2 embarquée (fichier local), WebSocket (STOMP/SockJS) pour le temps réel, envoi d'email via SMTP (Brevo).
- **Frontend** : Angular (standalone components, signals), Angular Material (thème Material 3), `@stomp/stompjs` + `sockjs-client` pour le temps réel.

## Fonctionnalités

- **Authentification par email** avec double vérification OTP :
  - Inscription : compte créé non-vérifié, code à 6 chiffres envoyé par email, activation par OTP.
  - Connexion : email + mot de passe, puis un second code OTP envoyé par email est requis pour finaliser la connexion.
  - Mot de passe oublié : réinitialisation par code OTP envoyé par email.
  - Affichage/masquage du mot de passe sur tous les formulaires.
- 3 rôles : `ADMIN`, `AGENT`, `USER`.
- Gestion de tickets : création, édition, filtres (statut/priorité/groupe), changement de statut, suppression, commentaires.
- Visibilité par rôle : un `USER` voit ses propres tickets + ceux des groupes dont il est membre ; `ADMIN`/`AGENT` voient tout.
- **Groupes de chat éphémères** : création/jonction par code d'invitation, discussion temps réel, partage de fichiers, et tickets liés au groupe (visibles et modifiables par tous les membres).
- Dashboard avec statistiques (réservé `ADMIN`/`AGENT`) et compte à rebours avant suppression automatique du compte (comptes de test éphémères, 24h).
- **Notifications temps réel** via WebSocket (tickets et messages de groupe).

## Lancer le projet en local

### Backend (port 8080)

```bash
cd backend
./mvnw spring-boot:run
```

Variables d'environnement pour l'envoi d'email (SMTP Brevo) — voir `backend/.env.local` (non versionné) :

```
BREVO_SMTP_KEY=...
```

Sans clé configurée, les codes OTP sont simplement affichés dans les logs du serveur (mode dev).

La base H2 est stockée dans `backend/data/ticketdb` (créée automatiquement). Au premier démarrage, des comptes et tickets de démonstration sont créés automatiquement (voir ci-dessous).

### Frontend (port 4200)

```bash
cd frontend
npm install
npm start
```

Puis ouvrir http://localhost:4200

## Comptes de démonstration

Créés automatiquement au premier démarrage du backend (mot de passe identique pour les 3, comptes permanents — pas d'auto-suppression) :

| Email                          | Mot de passe   | Rôle  |
|---------------------------------|----------------|-------|
| `admin@ticketplatform.local`    | `password123`  | ADMIN |
| `agent@ticketplatform.local`    | `password123`  | AGENT |
| `demo@ticketplatform.local`     | `password123`  | USER  |

4 tickets d'exemple sont créés avec des statuts/priorités variés pour peupler le dashboard.

## Architecture

```
ticket-platform/
  backend/   Spring Boot — API REST + WebSocket
  frontend/  Angular — SPA
```

Endpoints principaux : `/api/auth` (register, login, verify-otp, login-verify-otp, forgot/reset-password), `/api/tickets`, `/api/tickets/{id}/comments`, `/api/groups`, `/api/dashboard/stats`, `/api/account`. Topics WebSocket : `/topic/tickets`, `/topic/groups/{id}`.
