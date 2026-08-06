import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { API_BASE_URL } from './api-config';
import { Group, GroupMessage } from './models';

@Injectable({ providedIn: 'root' })
export class GroupService {
  private http = inject(HttpClient);

  private readonly groupsSignal = signal<Group[]>([]);
  readonly groups = this.groupsSignal.asReadonly();

  loadAll(): Observable<Group[]> {
    return this.http
      .get<Group[]>(`${API_BASE_URL}/groups`)
      .pipe(tap((groups) => this.groupsSignal.set(groups)));
  }

  get(id: number): Observable<Group> {
    return this.http.get<Group>(`${API_BASE_URL}/groups/${id}`);
  }

  create(name: string): Observable<Group> {
    return this.http
      .post<Group>(`${API_BASE_URL}/groups`, { name })
      .pipe(tap((group) => this.groupsSignal.update((list) => [group, ...list])));
  }

  join(code: string): Observable<Group> {
    return this.http.post<Group>(`${API_BASE_URL}/groups/join`, { code }).pipe(
      tap((group) => {
        this.groupsSignal.update((list) =>
          list.some((g) => g.id === group.id) ? list : [group, ...list]
        );
      })
    );
  }

  listMessages(groupId: number): Observable<GroupMessage[]> {
    return this.http.get<GroupMessage[]>(`${API_BASE_URL}/groups/${groupId}/messages`);
  }

  sendText(groupId: number, content: string): Observable<GroupMessage> {
    return this.http.post<GroupMessage>(`${API_BASE_URL}/groups/${groupId}/messages`, { content });
  }

  sendFile(groupId: number, file: File): Observable<GroupMessage> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<GroupMessage>(`${API_BASE_URL}/groups/${groupId}/messages/file`, formData);
  }

  downloadAttachment(groupId: number, messageId: number): Observable<Blob> {
    return this.http.get(`${API_BASE_URL}/groups/${groupId}/messages/${messageId}/attachment`, {
      responseType: 'blob',
    });
  }

  removeGroupFromList(groupId: number): void {
    this.groupsSignal.update((list) => list.filter((g) => g.id !== groupId));
  }
}
