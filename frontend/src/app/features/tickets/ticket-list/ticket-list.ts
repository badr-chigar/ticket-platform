import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { FormsModule } from '@angular/forms';
import { TicketService } from '../../../core/ticket.service';
import { TicketPriority, TicketStatus } from '../../../core/models';
import { StatusBadge } from '../../../shared/status-badge';

@Component({
  selector: 'app-ticket-list',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    FormsModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatTableModule,
    MatFormFieldModule,
    MatSelectModule,
    MatProgressSpinnerModule,
    StatusBadge,
  ],
  templateUrl: './ticket-list.html',
  styleUrl: './ticket-list.scss',
})
export class TicketList implements OnInit {
  private ticketService = inject(TicketService);

  tickets = this.ticketService.tickets;
  loading = signal(true);

  statusFilter: TicketStatus | '' = '';
  priorityFilter: TicketPriority | '' = '';

  columns = ['title', 'status', 'priority', 'category', 'group', 'assignedTo', 'createdAt'];

  ngOnInit(): void {
    this.refresh();
  }

  refresh(): void {
    this.loading.set(true);
    this.ticketService
      .loadAll(this.statusFilter || null, this.priorityFilter || null)
      .subscribe({ next: () => this.loading.set(false), error: () => this.loading.set(false) });
  }
}
