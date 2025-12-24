import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideZonelessChangeDetection } from '@angular/core';
import { ProfileService, HealthProfile } from './profile.service';
import { environment } from '../../../environments/environment';

describe('ProfileService', () => {
  let service: ProfileService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideZonelessChangeDetection(),
        provideHttpClient(),
        provideHttpClientTesting(),
        ProfileService
      ]
    });
    service = TestBed.inject(ProfileService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('getProfile', () => {
    it('should return profile on success', () => {
      const mockProfile: HealthProfile = {
        dateOfBirth: '1990-05-15',
        sex: 'male',
        knownConditions: ['Diabetes'],
        currentMedications: ['Metformin']
      };

      service.getProfile().subscribe(profile => {
        expect(profile).toEqual(mockProfile);
      });

      const req = httpMock.expectOne(`${environment.apiUrl}/users/profile`);
      expect(req.request.method).toBe('GET');
      req.flush({ success: true, data: mockProfile, timestamp: new Date().toISOString() });
    });

    it('should throw error on failure', () => {
      service.getProfile().subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.message).toBe('Failed to load profile');
        }
      });

      const req = httpMock.expectOne(`${environment.apiUrl}/users/profile`);
      req.flush({ success: false, message: 'Failed to load profile', timestamp: new Date().toISOString() });
    });
  });

  describe('updateProfile', () => {
    it('should return updated profile on success', () => {
      const updateRequest = {
        dateOfBirth: '1985-03-20',
        sex: 'female',
        knownConditions: ['Asthma'],
        currentMedications: ['Albuterol']
      };

      const mockResponse: HealthProfile = {
        dateOfBirth: '1985-03-20',
        sex: 'female',
        knownConditions: ['Asthma'],
        currentMedications: ['Albuterol']
      };

      service.updateProfile(updateRequest).subscribe(profile => {
        expect(profile).toEqual(mockResponse);
      });

      const req = httpMock.expectOne(`${environment.apiUrl}/users/profile`);
      expect(req.request.method).toBe('PUT');
      expect(req.request.body).toEqual(updateRequest);
      req.flush({ success: true, data: mockResponse, timestamp: new Date().toISOString() });
    });

    it('should throw error on failure', () => {
      service.updateProfile({}).subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.message).toBe('Validation error');
        }
      });

      const req = httpMock.expectOne(`${environment.apiUrl}/users/profile`);
      req.flush({ success: false, message: 'Validation error', timestamp: new Date().toISOString() });
    });
  });
});
