import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AuthService } from '../../core/auth.service';
import { API_BASE_URL } from '../../core/api-config';
import { DashboardStats } from '../../core/models';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink, MatCardModule, MatProgressSpinnerModule, MatButtonModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class Dashboard implements OnInit, OnDestroy {
  public authService = inject(AuthService);
  private http = inject(HttpClient);
  private router = inject(Router);
  private snackBar = inject(MatSnackBar);

  stats = signal<DashboardStats | null>(null);
  loading = signal(false);
  deleting = signal(false);
  canSeeStats = this.authService.hasRole('ADMIN', 'AGENT');

  countdown = signal<string | null>(null);
  private countdownInterval: ReturnType<typeof setInterval> | null = null;

  statusOrder = ['OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'];
  statusLabels: Record<string, string> = {
    OPEN: 'Ouverts',
    IN_PROGRESS: 'En cours',
    RESOLVED: 'Résolus',
    CLOSED: 'Fermés',
  };

  priorityOrder = ['LOW', 'MEDIUM', 'HIGH', 'URGENT'];
  priorityLabels: Record<string, string> = {
    LOW: 'Basse',
    MEDIUM: 'Moyenne',
    HIGH: 'Haute',
    URGENT: 'Urgente',
  };

  ngOnInit(): void {
    this.startCountdown();

    if (!this.canSeeStats) {
      return;
    }
    this.loading.set(true);
    this.http.get<DashboardStats>(`${API_BASE_URL}/dashboard/stats`).subscribe({
      next: (stats) => {
        this.stats.set(stats);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  ngOnDestroy(): void {
    if (this.countdownInterval) {
      clearInterval(this.countdownInterval);
    }
  }

  private startCountdown(): void {
    const expiresAt = this.authService.currentUser()?.expiresAt;
    if (!expiresAt) {
      return; // compte permanent (comptes demo)
    }

    const update = () => {
      const remainingMs = new Date(expiresAt).getTime() - Date.now();
      if (remainingMs <= 0) {
        this.countdown.set('Expiré');
        if (this.countdownInterval) {
          clearInterval(this.countdownInterval);
        }
        return;
      }
      const hours = Math.floor(remainingMs / 3_600_000);
      const minutes = Math.floor((remainingMs % 3_600_000) / 60_000);
      const seconds = Math.floor((remainingMs % 60_000) / 1000);
      this.countdown.set(
        `${String(hours).padStart(2, '0')}:${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`
      );
    };

    update();
    this.countdownInterval = setInterval(update, 1000);
  }

  endExperience(): void {
    if (!confirm('Terminer votre expérience va supprimer définitivement votre compte, vos tickets et vos groupes. Continuer ?')) {
      return;
    }
    this.deleting.set(true);
    this.http.delete(`${API_BASE_URL}/account/me`).subscribe({
      next: () => {
        this.deleting.set(false);
        this.authService.logout();
        this.snackBar.open('Vos données ont été supprimées. Merci pour votre test !', 'Fermer', { duration: 5000 });
        this.router.navigate(['/login']);
      },
      error: () => {
        this.deleting.set(false);
        this.snackBar.open('Erreur lors de la suppression, réessayez.', 'Fermer', { duration: 4000 });
      },
    });
  }
}
