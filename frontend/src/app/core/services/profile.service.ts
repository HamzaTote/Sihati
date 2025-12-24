import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';

export interface HealthProfile {
  dateOfBirth: string | null;
  sex: string | null;
  knownConditions: string[];
  currentMedications: string[];
}

export interface UpdateProfileRequest {
  dateOfBirth?: string | null;
  sex?: string | null;
  knownConditions?: string[];
  currentMedications?: string[];
}

interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data?: T;
  timestamp: string;
}

/**
 * Service for managing user health profiles.
 */
@Injectable({
  providedIn: 'root'
})
export class ProfileService {
  private readonly apiUrl = `${environment.apiUrl}/users`;

  constructor(private http: HttpClient) {}

  /**
   * Get the current user's health profile.
   * @returns Observable with the health profile
   */
  getProfile(): Observable<HealthProfile> {
    return this.http.get<ApiResponse<HealthProfile>>(`${this.apiUrl}/profile`)
      .pipe(
        map(response => {
          if (response.success && response.data) {
            return response.data;
          }
          throw new Error(response.message || 'Failed to load profile');
        })
      );
  }

  /**
   * Update the current user's health profile.
   * @param profile The profile data to update
   * @returns Observable with the updated health profile
   */
  updateProfile(profile: UpdateProfileRequest): Observable<HealthProfile> {
    return this.http.put<ApiResponse<HealthProfile>>(`${this.apiUrl}/profile`, profile)
      .pipe(
        map(response => {
          if (response.success && response.data) {
            return response.data;
          }
          throw new Error(response.message || 'Failed to update profile');
        })
      );
  }
}
