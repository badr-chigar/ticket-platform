import { Injectable, inject } from '@angular/core';
import { Client, IMessage, StompSubscription } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { MatSnackBar } from '@angular/material/snack-bar';
import { WS_URL } from './api-config';
import { GroupMessageEvent, TicketEvent } from './models';
import { TicketService } from './ticket.service';

const EVENT_LABELS: Record<string, string> = {
  CREATED: 'Nouveau ticket créé',
  UPDATED: 'Ticket mis à jour',
  STATUS_CHANGED: 'Statut de ticket modifié',
  ASSIGNED: 'Ticket assigné',
  DELETED: 'Ticket supprimé',
};

interface GroupSubscription {
  handler: (event: GroupMessageEvent) => void;
  sub?: StompSubscription;
}

@Injectable({ providedIn: 'root' })
export class WebSocketService {
  private ticketService = inject(TicketService);
  private snackBar = inject(MatSnackBar);

  private client: Client | null = null;
  private groupSubscriptions = new Map<number, GroupSubscription>();

  connect(): void {
    if (this.client?.active) {
      return;
    }

    this.client = new Client({
      webSocketFactory: () => new SockJS(WS_URL) as any,
      reconnectDelay: 5000,
      onConnect: () => {
        this.client?.subscribe('/topic/tickets', (message: IMessage) => {
          const event: TicketEvent = JSON.parse(message.body);
          this.ticketService.applyRealtimeEvent(event.type, event.ticket);
          const label = EVENT_LABELS[event.type] ?? 'Mise à jour';
          this.snackBar.open(`${label} : ${event.ticket.title}`, 'Fermer', { duration: 4000 });
        });

        for (const groupId of this.groupSubscriptions.keys()) {
          this.trySubscribeGroup(groupId);
        }
      },
    });

    this.client.activate();
  }

  disconnect(): void {
    this.client?.deactivate();
    this.client = null;
    this.groupSubscriptions.clear();
  }

  subscribeToGroup(groupId: number, handler: (event: GroupMessageEvent) => void): void {
    this.groupSubscriptions.set(groupId, { handler });
    this.trySubscribeGroup(groupId);
  }

  unsubscribeFromGroup(groupId: number): void {
    this.groupSubscriptions.get(groupId)?.sub?.unsubscribe();
    this.groupSubscriptions.delete(groupId);
  }

  private trySubscribeGroup(groupId: number): void {
    if (!this.client?.connected) {
      return;
    }
    const entry = this.groupSubscriptions.get(groupId);
    if (!entry || entry.sub) {
      return;
    }
    entry.sub = this.client.subscribe(`/topic/groups/${groupId}`, (message: IMessage) => {
      entry.handler(JSON.parse(message.body));
    });
  }
}
