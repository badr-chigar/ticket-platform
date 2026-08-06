import { Injectable, inject, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { API_BASE_URL } from './api-config';
import { Comment, Ticket, TicketPriority, TicketRequest, TicketStatus } from './models';

@Injectable({ providedIn: 'root' })
export class TicketService {
  private http = inject(HttpClient);

  private readonly ticketsSignal = signal<Ticket[]>([]);
  readonly tickets = this.ticketsSignal.asReadonly();

  loadAll(status?: TicketStatus | null, priority?: TicketPriority | null, groupId?: number | null): Observable<Ticket[]> {
    let params = new HttpParams();
    if (status) {
      params = params.set('status', status);
    }
    if (priority) {
      params = params.set('priority', priority);
    }
    if (groupId) {
      params = params.set('groupId', groupId);
    }
    return this.http
      .get<Ticket[]>(`${API_BASE_URL}/tickets`, { params })
      .pipe(tap((tickets) => this.ticketsSignal.set(tickets)));
  }

  get(id: number): Observable<Ticket> {
    return this.http.get<Ticket>(`${API_BASE_URL}/tickets/${id}`);
  }

  create(request: TicketRequest): Observable<Ticket> {
    return this.http
      .post<Ticket>(`${API_BASE_URL}/tickets`, request)
      .pipe(tap((ticket) => this.ticketsSignal.update((list) => [ticket, ...list])));
  }

  update(id: number, request: TicketRequest): Observable<Ticket> {
    return this.http
      .put<Ticket>(`${API_BASE_URL}/tickets/${id}`, request)
      .pipe(tap((ticket) => this.replaceInList(ticket)));
  }

  updateStatus(id: number, status: TicketStatus): Observable<Ticket> {
    return this.http
      .patch<Ticket>(`${API_BASE_URL}/tickets/${id}/status`, { status })
      .pipe(tap((ticket) => this.replaceInList(ticket)));
  }

  assign(id: number, assignedToUserId: number | null): Observable<Ticket> {
    return this.http
      .patch<Ticket>(`${API_BASE_URL}/tickets/${id}/assign`, { assignedToUserId })
      .pipe(tap((ticket) => this.replaceInList(ticket)));
  }

  delete(id: number): Observable<void> {
    return this.http
      .delete<void>(`${API_BASE_URL}/tickets/${id}`)
      .pipe(tap(() => this.ticketsSignal.update((list) => list.filter((t) => t.id !== id))));
  }

  listComments(ticketId: number): Observable<Comment[]> {
    return this.http.get<Comment[]>(`${API_BASE_URL}/tickets/${ticketId}/comments`);
  }

  addComment(ticketId: number, content: string): Observable<Comment> {
    return this.http.post<Comment>(`${API_BASE_URL}/tickets/${ticketId}/comments`, { content });
  }

  /** Applique un evenement recu via WebSocket a la liste locale (utilise par WebSocketService). */
  applyRealtimeEvent(type: string, ticket: Ticket): void {
    if (type === 'DELETED') {
      this.ticketsSignal.update((list) => list.filter((t) => t.id !== ticket.id));
      return;
    }
    if (type === 'CREATED') {
      this.ticketsSignal.update((list) =>
        list.some((t) => t.id === ticket.id) ? list : [ticket, ...list]
      );
      return;
    }
    this.replaceInList(ticket);
  }

  private replaceInList(ticket: Ticket): void {
    this.ticketsSignal.update((list) => {
      const exists = list.some((t) => t.id === ticket.id);
      return exists ? list.map((t) => (t.id === ticket.id ? ticket : t)) : [ticket, ...list];
    });
  }
}
