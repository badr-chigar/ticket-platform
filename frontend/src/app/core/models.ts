export type Role = 'ADMIN' | 'AGENT' | 'USER';

export type TicketStatus = 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'CLOSED';

export type TicketPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';

export interface AuthResponse {
  token: string;
  userId: number;
  username: string;
  tag: string;
  role: Role;
  expiresAt: string | null;
}

export interface RegisterResponse {
  message: string;
  email: string;
}

export interface CurrentUser {
  userId: number;
  username: string;
  tag: string;
  role: Role;
  expiresAt: string | null;
}

export interface Ticket {
  id: number;
  title: string;
  description: string | null;
  status: TicketStatus;
  priority: TicketPriority;
  category: string | null;
  createdById: number;
  createdByUsername: string;
  assignedToId: number | null;
  assignedToUsername: string | null;
  groupId: number | null;
  groupName: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface TicketRequest {
  title: string;
  description: string | null;
  priority: TicketPriority;
  category: string | null;
  groupId: number | null;
}

export interface Comment {
  id: number;
  ticketId: number;
  authorUsername: string;
  content: string;
  createdAt: string;
}

export interface DashboardStats {
  total: number;
  byStatus: Record<string, number>;
  byPriority: Record<string, number>;
}

export interface TicketEvent {
  type: 'CREATED' | 'UPDATED' | 'STATUS_CHANGED' | 'ASSIGNED' | 'DELETED';
  ticket: Ticket;
}

export interface Group {
  id: number;
  name: string;
  inviteCode: string;
  createdById: number;
  createdByDisplayName: string;
  isOwner: boolean;
  createdAt: string;
}

export interface GroupMessage {
  id: number;
  groupId: number;
  senderId: number;
  senderDisplayName: string;
  content: string | null;
  hasAttachment: boolean;
  attachmentFilename: string | null;
  createdAt: string;
}

export interface GroupMessageEvent {
  type: 'MESSAGE' | 'GROUP_DELETED';
  message: GroupMessage;
}
