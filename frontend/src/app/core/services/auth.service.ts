import { Injectable, PLATFORM_ID, inject } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { BehaviorSubject, Observable, throwError } from 'rxjs';
import { catchError, map, tap } from 'rxjs/operators';
import { environment } from '../../../environments/environment';

export interface RegisterRequest {
  email: string;
  password: string;
  name: string;
}

export interface RegisterResponse {
  id: string;
  email: string;
  name: string;
  createdAt: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
  tokenType: string;
}

export interface RefreshTokenRequest {
  refreshToken: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data?: T;
  timestamp: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly apiUrl = `${environment.apiUrl}/auth`;
  private readonly REFRESH_TOKEN_KEY = 'refreshToken';
  private readonly platformId = inject(PLATFORM_ID);
  
  // In-memory access token storage (more secure than localStorage)
  private accessToken: string | null = null;
  
  // Authentication state observable
  private isAuthenticatedSubject = new BehaviorSubject<boolean>(false);
  public isAuthenticated$ = this.isAuthenticatedSubject.asObservable();

  constructor(private http: HttpClient) {
    // Check for existing refresh token on initialization (only in browser)
    if (isPlatformBrowser(this.platformId)) {
      this.isAuthenticatedSubject.next(this.hasValidToken());
      this.checkAuthState();
    }
  }

  /**
   * Check if user has a valid token on app initialization.
   */
  private hasValidToken(): boolean {
    return !!this.getRefreshToken();
  }

  /**
   * Check authentication state and try to refresh if needed.
   */
  private checkAuthState(): void {
    const refreshToken = this.getRefreshToken();
    if (refreshToken && !this.accessToken) {
      // Try to refresh the token silently
      this.refreshToken().subscribe({
        next: () => this.isAuthenticatedSubject.next(true),
        error: () => {
          this.clearTokens();
          this.isAuthenticatedSubject.next(false);
        }
      });
    }
  }

  /**
   * Register a new user.
   * @param email User's email address
   * @param password User's password
   * @param name User's full name
   * @returns Observable with registration response
   */
  register(email: string, password: string, name: string): Observable<RegisterResponse> {
    const request: RegisterRequest = { email, password, name };
    
    return this.http.post<ApiResponse<RegisterResponse>>(`${this.apiUrl}/register`, request)
      .pipe(
        map(response => {
          if (response.success && response.data) {
            return response.data;
          }
          throw new Error(response.message || 'Registration failed');
        }),
        catchError(this.handleError)
      );
  }

  /**
   * Login a user with email and password.
   * @param email User's email address
   * @param password User's password
   * @returns Observable with login response
   */
  login(email: string, password: string): Observable<LoginResponse> {
    const request: LoginRequest = { email, password };
    
    return this.http.post<ApiResponse<LoginResponse>>(`${this.apiUrl}/login`, request)
      .pipe(
        map(response => {
          if (response.success && response.data) {
            return response.data;
          }
          throw new Error(response.message || 'Login failed');
        }),
        tap(response => {
          this.storeTokens(response.accessToken, response.refreshToken);
          this.isAuthenticatedSubject.next(true);
        }),
        catchError(this.handleError)
      );
  }

  /**
   * Refresh the access token using the stored refresh token.
   * @returns Observable with new tokens
   */
  refreshToken(): Observable<LoginResponse> {
    const refreshTokenValue = this.getRefreshToken();
    if (!refreshTokenValue) {
      return throwError(() => new Error('No refresh token available'));
    }

    const request: RefreshTokenRequest = { refreshToken: refreshTokenValue };
    
    return this.http.post<ApiResponse<LoginResponse>>(`${this.apiUrl}/refresh`, request)
      .pipe(
        map(response => {
          if (response.success && response.data) {
            return response.data;
          }
          throw new Error(response.message || 'Token refresh failed');
        }),
        tap(response => {
          this.storeTokens(response.accessToken, response.refreshToken);
        }),
        catchError(error => {
          this.clearTokens();
          this.isAuthenticatedSubject.next(false);
          return this.handleError(error);
        })
      );
  }

  /**
   * Logout the user by clearing all tokens.
   */
  logout(): void {
    this.clearTokens();
    this.isAuthenticatedSubject.next(false);
  }

  /**
   * Get the current access token.
   * @returns The access token or null if not available
   */
  getAccessToken(): string | null {
    return this.accessToken;
  }

  /**
   * Get the stored refresh token.
   * @returns The refresh token or null if not available
   */
  getRefreshToken(): string | null {
    if (!isPlatformBrowser(this.platformId)) {
      return null;
    }
    return localStorage.getItem(this.REFRESH_TOKEN_KEY);
  }

  /**
   * Check if the user is currently authenticated.
   * @returns true if authenticated
   */
  isAuthenticated(): boolean {
    return this.isAuthenticatedSubject.value;
  }

  /**
   * Get current user info from JWT token.
   * @returns User info or null if not authenticated
   */
  getCurrentUser(): { email: string; name: string; id: string } | null {
    const token = this.accessToken;
    if (!token) return null;

    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      return {
        id: payload.sub,
        email: payload.email || '',
        name: payload.name || ''
      };
    } catch {
      return null;
    }
  }

  /**
   * Store tokens securely.
   * Access token in memory, refresh token in localStorage.
   */
  private storeTokens(accessToken: string, refreshToken: string): void {
    this.accessToken = accessToken;
    if (isPlatformBrowser(this.platformId)) {
      localStorage.setItem(this.REFRESH_TOKEN_KEY, refreshToken);
    }
  }

  /**
   * Clear all stored tokens.
   */
  private clearTokens(): void {
    this.accessToken = null;
    if (isPlatformBrowser(this.platformId)) {
      localStorage.removeItem(this.REFRESH_TOKEN_KEY);
    }
  }

  /**
   * Handle HTTP errors and map to user-friendly messages.
   */
  private handleError(error: HttpErrorResponse): Observable<never> {
    let errorMessage = 'An unexpected error occurred';

    if (error.error instanceof ErrorEvent) {
      // Client-side error
      errorMessage = error.error.message;
    } else {
      // Server-side error
      if (error.status === 401) {
        errorMessage = error.error?.message || 'Invalid email or password';
      } else if (error.status === 409) {
        errorMessage = 'Email already registered';
      } else if (error.status === 400) {
        // Validation errors
        if (error.error?.data) {
          const validationErrors = error.error.data;
          const messages = Object.values(validationErrors).join(', ');
          errorMessage = messages || 'Validation failed';
        } else {
          errorMessage = error.error?.message || 'Invalid request';
        }
      } else if (error.status === 0) {
        errorMessage = 'Unable to connect to server';
      } else {
        errorMessage = error.error?.message || 'An error occurred';
      }
    }

    return throwError(() => new Error(errorMessage));
  }
}
