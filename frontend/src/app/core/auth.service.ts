import { Injectable, computed, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { API_BASE_URL } from './api-config';
import { AuthResponse, CurrentUser, RegisterResponse, Role } from './models';

const STORAGE_KEY = 'ticket_platform_auth';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly currentUserSignal = signal<CurrentUser | null>(this.readStoredUser());
  private readonly tokenSignal = signal<string | null>(this.readStoredToken());

  readonly currentUser = this.currentUserSignal.asReadonly();
  readonly isAuthenticated = computed(() => this.currentUserSignal() !== null);

  constructor(private http: HttpClient) {}

  register(username: string, email: string, password: string): Observable<RegisterResponse> {
    return this.http.post<RegisterResponse>(`${API_BASE_URL}/auth/register`, { username, email, password });
  }

  verifyOtp(email: string, code: string): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${API_BASE_URL}/auth/verify-otp`, { email, code })
      .pipe(tap((res) => this.persistSession(res)));
  }

  resendOtp(email: string): Observable<RegisterResponse> {
    return this.http.post<RegisterResponse>(`${API_BASE_URL}/auth/resend-otp`, { email });
  }

  forgotPassword(email: string): Observable<RegisterResponse> {
    return this.http.post<RegisterResponse>(`${API_BASE_URL}/auth/forgot-password`, { email });
  }

  resetPassword(email: string, code: string, newPassword: string): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${API_BASE_URL}/auth/reset-password`, { email, code, newPassword })
      .pipe(tap((res) => this.persistSession(res)));
  }

  login(email: string, password: string): Observable<RegisterResponse> {
    return this.http.post<RegisterResponse>(`${API_BASE_URL}/auth/login`, { email, password });
  }

  verifyLoginOtp(email: string, code: string): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${API_BASE_URL}/auth/login-verify-otp`, { email, code })
      .pipe(tap((res) => this.persistSession(res)));
  }

  resendLoginOtp(email: string): Observable<RegisterResponse> {
    return this.http.post<RegisterResponse>(`${API_BASE_URL}/auth/resend-login-otp`, { email });
  }

  logout(): void {
    localStorage.removeItem(STORAGE_KEY);
    this.currentUserSignal.set(null);
    this.tokenSignal.set(null);
  }

  getToken(): string | null {
    return this.tokenSignal();
  }

  hasRole(...roles: Role[]): boolean {
    const user = this.currentUserSignal();
    return !!user && roles.includes(user.role);
  }

  private persistSession(res: AuthResponse): void {
    const user: CurrentUser = {
      userId: res.userId,
      username: res.username,
      tag: res.tag,
      role: res.role,
      expiresAt: res.expiresAt,
    };
    localStorage.setItem(STORAGE_KEY, JSON.stringify({ token: res.token, user }));
    this.currentUserSignal.set(user);
    this.tokenSignal.set(res.token);
  }

  private readStoredUser(): CurrentUser | null {
    const raw = this.readStorage();
    return raw?.user ?? null;
  }

  private readStoredToken(): string | null {
    const raw = this.readStorage();
    return raw?.token ?? null;
  }

  private readStorage(): { token: string; user: CurrentUser } | null {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  }
}
