import { Component } from '@angular/core';

@Component({
  selector: 'app-test-notice-banner',
  standalone: true,
  template: `
    <div class="notice">
      <strong>⚠️ Environnement de test.</strong>
      Ni votre email ni votre mot de passe ne sont exposés ailleurs dans l'application.
      Votre compte est automatiquement supprimé 24h après vérification. Une fois vos tests
      terminés, pensez à cliquer sur <em>« Terminer mon expérience »</em> (disponible sur le
      dashboard) pour supprimer immédiatement vos données.
    </div>
  `,
  styles: [
    `
      .notice {
        max-width: 420px;
        margin: 0 auto 16px;
        padding: 12px 16px;
        background: #fff8e1;
        border: 1px solid #ffe082;
        border-radius: 8px;
        font-size: 0.8rem;
        line-height: 1.4;
        color: #5d4a12;
      }
    `,
  ],
})
export class TestNoticeBanner {}
