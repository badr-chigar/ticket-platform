import { Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { AuthService } from '../../../core/auth.service';

@Component({
  selector: 'app-reset-password',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './reset-password.html',
  styleUrl: './reset-password.scss',
})
export class ResetPassword {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);

  loading = signal(false);
  resending = signal(false);
  errorMessage = signal<string | null>(null);
  infoMessage = signal<string | null>(null);
  passwordVisible = signal(false);
  email = this.route.snapshot.queryParamMap.get('email') ?? '';

  form = this.fb.group({
    code: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(6)]],
    newPassword: ['', [Validators.required, Validators.minLength(6)]],
  });

  togglePasswordVisibility(): void {
    this.passwordVisible.update((v) => !v);
  }

  submit(): void {
    if (this.form.invalid || !this.email) {
      return;
    }
    this.loading.set(true);
    this.errorMessage.set(null);
    const { code, newPassword } = this.form.getRawValue();
    this.authService.resetPassword(this.email, code!, newPassword!).subscribe({
      next: () => {
        this.loading.set(false);
        this.authService.logout();
        this.router.navigate(['/login'], { queryParams: { reset: '1' } });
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
    this.authService.forgotPassword(this.email).subscribe({
      next: () => {
        this.resending.set(false);
        this.infoMessage.set('Un nouveau code a été envoyé.');
      },
      error: () => this.resending.set(false),
    });
  }
}
