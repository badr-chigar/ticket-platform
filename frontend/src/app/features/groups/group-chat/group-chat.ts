import { Component, ElementRef, OnDestroy, OnInit, ViewChild, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatListModule } from '@angular/material/list';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatTabsModule } from '@angular/material/tabs';
import { MatSelectModule } from '@angular/material/select';
import { GroupService } from '../../../core/group.service';
import { WebSocketService } from '../../../core/websocket.service';
import { AuthService } from '../../../core/auth.service';
import { TicketService } from '../../../core/ticket.service';
import { Group, GroupMessage, GroupMessageEvent, Ticket, TicketStatus } from '../../../core/models';
import { StatusBadge } from '../../../shared/status-badge';

@Component({
  selector: 'app-group-chat',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
    MatListModule,
    MatProgressSpinnerModule,
    MatTooltipModule,
    MatTabsModule,
    MatSelectModule,
    StatusBadge,
  ],
  templateUrl: './group-chat.html',
  styleUrl: './group-chat.scss',
})
export class GroupChat implements OnInit, OnDestroy {
  private groupService = inject(GroupService);
  private webSocketService = inject(WebSocketService);
  public authService = inject(AuthService);
  private ticketService = inject(TicketService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private snackBar = inject(MatSnackBar);

  @ViewChild('fileInput') fileInput?: ElementRef<HTMLInputElement>;
  @ViewChild('messagesEnd') messagesEnd?: ElementRef<HTMLDivElement>;

  groups = this.groupService.groups;
  selectedGroup = signal<Group | null>(null);
  messages = signal<GroupMessage[]>([]);
  loadingGroups = signal(true);
  loadingMessages = signal(false);
  sending = signal(false);

  groupTickets = signal<Ticket[]>([]);
  loadingTickets = signal(false);

  newGroupName = '';
  joinCode = '';
  newMessage = '';
  creatingGroup = false;
  joiningGroup = false;
  copiedCode = signal(false);

  ngOnInit(): void {
    this.loadingGroups.set(true);
    this.groupService.loadAll().subscribe({
      next: () => {
        this.loadingGroups.set(false);
        const idParam = this.route.snapshot.paramMap.get('id');
        if (idParam) {
          const group = this.groups().find((g) => g.id === Number(idParam));
          if (group) {
            this.selectGroup(group);
          }
        }
      },
      error: () => this.loadingGroups.set(false),
    });
  }

  ngOnDestroy(): void {
    const current = this.selectedGroup();
    if (current) {
      this.webSocketService.unsubscribeFromGroup(current.id);
    }
  }

  selectGroup(group: Group): void {
    const previous = this.selectedGroup();
    if (previous) {
      this.webSocketService.unsubscribeFromGroup(previous.id);
    }

    this.selectedGroup.set(group);
    this.router.navigate(['/groups', group.id]);
    this.loadingMessages.set(true);
    this.groupService.listMessages(group.id).subscribe({
      next: (messages) => {
        this.messages.set(messages);
        this.loadingMessages.set(false);
        this.scrollToBottom();
      },
      error: () => this.loadingMessages.set(false),
    });

    this.loadGroupTickets(group.id);

    this.webSocketService.subscribeToGroup(group.id, (event: GroupMessageEvent) => {
      if (event.type === 'MESSAGE') {
        this.messages.update((list) => [...list, event.message]);
        this.scrollToBottom();
      }
    });
  }

  loadGroupTickets(groupId: number): void {
    this.loadingTickets.set(true);
    this.ticketService.loadAll(null, null, groupId).subscribe({
      next: (tickets) => {
        this.groupTickets.set(tickets);
        this.loadingTickets.set(false);
      },
      error: () => this.loadingTickets.set(false),
    });
  }

  changeTicketStatus(ticket: Ticket, status: TicketStatus): void {
    this.ticketService.updateStatus(ticket.id, status).subscribe((updated) => {
      this.groupTickets.update((list) => list.map((t) => (t.id === updated.id ? updated : t)));
    });
  }

  createGroup(): void {
    if (!this.newGroupName.trim()) {
      return;
    }
    this.creatingGroup = true;
    this.groupService.create(this.newGroupName.trim()).subscribe({
      next: (group) => {
        this.creatingGroup = false;
        this.newGroupName = '';
        this.selectGroup(group);
      },
      error: (err) => {
        this.creatingGroup = false;
        this.snackBar.open(err?.error?.message ?? 'Erreur lors de la création du groupe', 'Fermer', {
          duration: 5000,
        });
      },
    });
  }

  joinGroup(): void {
    if (!this.joinCode.trim()) {
      return;
    }
    this.joiningGroup = true;
    this.groupService.join(this.joinCode.trim()).subscribe({
      next: (group) => {
        this.joiningGroup = false;
        this.joinCode = '';
        this.selectGroup(group);
      },
      error: (err) => {
        this.joiningGroup = false;
        this.snackBar.open(err?.error?.message ?? 'Code invalide', 'Fermer', { duration: 4000 });
      },
    });
  }

  sendMessage(): void {
    const group = this.selectedGroup();
    if (!group || !this.newMessage.trim()) {
      return;
    }
    this.sending.set(true);
    this.groupService.sendText(group.id, this.newMessage.trim()).subscribe({
      next: () => {
        this.sending.set(false);
        this.newMessage = '';
      },
      error: () => this.sending.set(false),
    });
  }

  triggerFilePicker(): void {
    this.fileInput?.nativeElement.click();
  }

  onFileSelected(event: Event): void {
    const group = this.selectedGroup();
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!group || !file) {
      return;
    }
    this.sending.set(true);
    this.groupService.sendFile(group.id, file).subscribe({
      next: () => {
        this.sending.set(false);
        input.value = '';
      },
      error: () => {
        this.sending.set(false);
        input.value = '';
        this.snackBar.open("Erreur lors de l'envoi du fichier", 'Fermer', { duration: 4000 });
      },
    });
  }

  downloadAttachment(message: GroupMessage): void {
    const group = this.selectedGroup();
    if (!group) {
      return;
    }
    this.groupService.downloadAttachment(group.id, message.id).subscribe((blob) => {
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = message.attachmentFilename ?? 'fichier';
      a.click();
      URL.revokeObjectURL(url);
    });
  }

  copyInviteCode(): void {
    const group = this.selectedGroup();
    if (!group) {
      return;
    }
    navigator.clipboard.writeText(group.inviteCode).then(() => {
      this.copiedCode.set(true);
      setTimeout(() => this.copiedCode.set(false), 2000);
    });
  }

  backToList(): void {
    const current = this.selectedGroup();
    if (current) {
      this.webSocketService.unsubscribeFromGroup(current.id);
    }
    this.selectedGroup.set(null);
    this.router.navigate(['/groups']);
  }

  isMine(message: GroupMessage): boolean {
    return message.senderId === this.authService.currentUser()?.userId;
  }

  private scrollToBottom(): void {
    setTimeout(() => this.messagesEnd?.nativeElement.scrollIntoView({ behavior: 'smooth' }), 50);
  }
}
