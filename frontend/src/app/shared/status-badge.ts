import { Component, Input } from '@angular/core';
import { TicketPriority, TicketStatus } from '../core/models';

const STATUS_LABELS: Record<TicketStatus, string> = {
  OPEN: 'Ouvert',
  IN_PROGRESS: 'En cours',
  RESOLVED: 'Résolu',
  CLOSED: 'Fermé',
};

const PRIORITY_LABELS: Record<TicketPriority, string> = {
  LOW: 'Basse',
  MEDIUM: 'Moyenne',
  HIGH: 'Haute',
  URGENT: 'Urgente',
};

@Component({
  selector: 'app-status-badge',
  standalone: true,
  template: `<span class="badge" [class]="'badge-' + kind()">{{ label() }}</span>`,
  styles: [
    `
      .badge {
        display: inline-block;
        padding: 2px 10px;
        border-radius: 12px;
        font-size: 0.75rem;
        font-weight: 600;
        white-space: nowrap;
      }
      .badge-open { background: #e3f2fd; color: #1565c0; }
      .badge-in_progress { background: #fff3e0; color: #ef6c00; }
      .badge-resolved { background: #e8f5e9; color: #2e7d32; }
      .badge-closed { background: #eceff1; color: #546e7a; }
      .badge-low { background: #eceff1; color: #546e7a; }
      .badge-medium { background: #e3f2fd; color: #1565c0; }
      .badge-high { background: #fff3e0; color: #ef6c00; }
      .badge-urgent { background: #ffebee; color: #c62828; }
    `,
  ],
})
export class StatusBadge {
  @Input() type: 'status' | 'priority' = 'status';
  @Input() value!: TicketStatus | TicketPriority;

  kind(): string {
    return this.value.toLowerCase();
  }

  label(): string {
    return this.type === 'status'
      ? STATUS_LABELS[this.value as TicketStatus]
      : PRIORITY_LABELS[this.value as TicketPriority];
  }
}
