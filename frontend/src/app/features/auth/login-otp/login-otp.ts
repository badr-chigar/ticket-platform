import { Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { AuthService } from '../../../core/auth.service';

@Component({
  selector: 'app-login-otp',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './login-otp.html',
  styleUrl: './login-otp.scss',
})
export class LoginOtp {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);

  loading = signal(false);
  resending = signal(false);
  errorMessage = signal<string | null>(null);
  infoMessage = signal<string | null>(null);
  email = this.route.snapshot.queryParamMap.get('email') ?? '';

  form = this.fb.group({
    code: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(12)]],
  });

  submit(): void {
    if (this.form.invalid || !this.email) {
      return;
    }
    this.loading.set(true);
    this.errorMessage.set(null);
    this.authService.verifyLoginOtp(this.email, this.form.getRawValue().code!).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate(['/dashboard']);
      },
      error: (err) => {
        this.loading.set(false);
        this.errorMessage.set(err?.error?.message ?? 'Code invalide ou expiré');
      },
    });
  }

  resend(): void {
    if (!this.email) {
      return;
    }
    this.resending.set(true);
    this.infoMessage.set(null);
    this.authService.resendLoginOtp(this.email).subscribe({
      next: () => {
        this.resending.set(false);
        this.infoMessage.set('Un nouveau code a été envoyé.');
      },
      error: (err) => {
        this.resending.set(false);
        this.errorMessage.set(err?.error?.message ?? 'Erreur lors du renvoi du code');
      },
    });
  }
}
