package ma.badrchigar.ticketplatform.controller;

import ma.badrchigar.ticketplatform.dto.account.AccountInfo;
import ma.badrchigar.ticketplatform.security.AppUserDetails;
import ma.badrchigar.ticketplatform.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/me")
    public AccountInfo me(@AuthenticationPrincipal AppUserDetails principal) {
        var user = principal.getUser();
        return new AccountInfo(user.getId(), user.getUsername(), user.getTag(), user.getRole(),
                user.isEmailVerified(), user.getExpiresAt());
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMe(@AuthenticationPrincipal AppUserDetails principal) {
        accountService.deleteAccount(principal.getUser());
        return ResponseEntity.noContent().build();
    }
}
