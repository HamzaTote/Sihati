import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';

interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data?: T;
  timestamp: string;
}

export interface SessionInfo {
  id: string;
  deviceInfo: string;
  lastActive: string;
  isCurrent: boolean;
}

export interface UserExportData {
  exportDate: string;
  user: {
    id: string;
    email: string;
    name: string;
    createdAt: string;
  };
  healthProfile: Record<string, unknown>;
  documents: unknown[];
  metrics: unknown[];
}

@Injectable({
  providedIn: 'root'
})
export class SettingsService {
  private http = inject(HttpClient);
  private readonly authUrl = `${environment.apiUrl}/auth`;
  private readonly usersUrl = `${environment.apiUrl}/users`;

  /**
   * Change user password.
   */
  changePassword(currentPassword: string, newPassword: string): Observable<void> {
    return this.http.put<ApiResponse<void>>(
      `${this.authUrl}/password`,
      { currentPassword, newPassword }
    ).pipe(
      map(() => void 0)
    );
  }

  /**
   * Export all user data as JSON.
   */
  exportUserData(): Observable<UserExportData> {
    return this.http.get<ApiResponse<UserExportData>>(
      `${this.usersUrl}/export`
    ).pipe(
      map(response => response.data!)
    );
  }

  /**
   * Delete user account.
   */
  deleteAccount(password: string): Observable<void> {
    return this.http.delete<ApiResponse<void>>(
      `${this.usersUrl}/me`,
      { body: { password } }
    ).pipe(
      map(() => void 0)
    );
  }

  /**
   * Get active sessions.
   */
  getActiveSessions(): Observable<SessionInfo[]> {
    return this.http.get<ApiResponse<SessionInfo[]>>(
      `${this.authUrl}/sessions`
    ).pipe(
      map(response => response.data || [])
    );
  }

  /**
   * Logout from all devices.
   */
  logoutAllDevices(): Observable<void> {
    return this.http.delete<ApiResponse<void>>(
      `${this.authUrl}/sessions`
    ).pipe(
      map(() => void 0)
    );
  }
}
