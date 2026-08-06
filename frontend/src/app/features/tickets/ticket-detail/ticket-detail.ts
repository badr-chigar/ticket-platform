import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDividerModule } from '@angular/material/divider';
import { TicketService } from '../../../core/ticket.service';
import { AuthService } from '../../../core/auth.service';
import { Comment, Ticket, TicketStatus } from '../../../core/models';
import { StatusBadge } from '../../../shared/status-badge';

@Component({
  selector: 'app-ticket-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    FormsModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatSelectModule,
    MatInputModule,
    MatProgressSpinnerModule,
    MatDividerModule,
    StatusBadge,
  ],
  templateUrl: './ticket-detail.html',
  styleUrl: './ticket-detail.scss',
})
export class TicketDetail implements OnInit {
  private ticketService = inject(TicketService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  public authService = inject(AuthService);

  ticket = signal<Ticket | null>(null);
  comments = signal<Comment[]>([]);
  loading = signal(true);
  newComment = '';
  postingComment = signal(false);

  ticketId(): number {
    return Number(this.route.snapshot.paramMap.get('id'));
  }

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.ticketService.get(this.ticketId()).subscribe({
      next: (ticket) => {
        this.ticket.set(ticket);
        this.loading.set(false);
        this.loadComments();
      },
      error: () => this.loading.set(false),
    });
  }

  loadComments(): void {
    this.ticketService.listComments(this.ticketId()).subscribe((comments) => this.comments.set(comments));
  }

  changeStatus(status: TicketStatus): void {
    this.ticketService.updateStatus(this.ticketId(), status).subscribe((ticket) => this.ticket.set(ticket));
  }

  postComment(): void {
    if (!this.newComment.trim()) {
      return;
    }
    this.postingComment.set(true);
    this.ticketService.addComment(this.ticketId(), this.newComment.trim()).subscribe({
      next: (comment) => {
        this.comments.update((list) => [...list, comment]);
        this.newComment = '';
        this.postingComment.set(false);
      },
      error: () => this.postingComment.set(false),
    });
  }

  deleteTicket(): void {
    if (!confirm('Supprimer ce ticket ?')) {
      return;
    }
    this.ticketService.delete(this.ticketId()).subscribe(() => this.router.navigate(['/tickets']));
  }
}
