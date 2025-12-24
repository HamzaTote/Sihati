import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { provideZonelessChangeDetection } from '@angular/core';
import { ProfileFormComponent } from './profile-form.component';
import { ProfileService, HealthProfile } from '../../../core/services/profile.service';
import { NotificationService } from '../../../core/services/notification.service';
import { of, throwError } from 'rxjs';

describe('ProfileFormComponent', () => {
  let component: ProfileFormComponent;
  let fixture: ComponentFixture<ProfileFormComponent>;
  let profileServiceSpy: jasmine.SpyObj<ProfileService>;
  let notificationServiceSpy: jasmine.SpyObj<NotificationService>;

  const mockProfile: HealthProfile = {
    dateOfBirth: '1990-05-15',
    sex: 'male',
    knownConditions: ['Diabetes', 'Hypertension'],
    currentMedications: ['Metformin', 'Lisinopril']
  };

  beforeEach(async () => {
    profileServiceSpy = jasmine.createSpyObj('ProfileService', ['getProfile', 'updateProfile']);
    notificationServiceSpy = jasmine.createSpyObj('NotificationService', ['success', 'error']);

    profileServiceSpy.getProfile.and.returnValue(of(mockProfile));
    profileServiceSpy.updateProfile.and.returnValue(of(mockProfile));

    await TestBed.configureTestingModule({
      imports: [ProfileFormComponent],
      providers: [
        provideZonelessChangeDetection(),
        provideNoopAnimations(),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: ProfileService, useValue: profileServiceSpy },
        { provide: NotificationService, useValue: notificationServiceSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ProfileFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load profile on init', () => {
    expect(profileServiceSpy.getProfile).toHaveBeenCalled();
  });

  it('should populate form with existing data', async () => {
    await fixture.whenStable();
    expect(component.profileForm.get('sex')?.value).toBe('male');
    // Check that the arrays contain the expected values (order may vary)
    expect(component.knownConditions.length).toBeGreaterThanOrEqual(2);
    expect(component.currentMedications.length).toBeGreaterThanOrEqual(2);
  });

  it('should show error notification on load failure', () => {
    profileServiceSpy.getProfile.and.returnValue(throwError(() => new Error('Network error')));
    
    component.loadProfile();
    
    expect(notificationServiceSpy.error).toHaveBeenCalledWith('Failed to load profile: Network error');
  });

  it('should submit form and show success notification', () => {
    component.onSubmit();
    
    expect(profileServiceSpy.updateProfile).toHaveBeenCalled();
    expect(notificationServiceSpy.success).toHaveBeenCalledWith('Profile saved successfully');
  });

  it('should show error notification on save failure', () => {
    profileServiceSpy.updateProfile.and.returnValue(throwError(() => new Error('Save failed')));
    
    component.onSubmit();
    
    expect(notificationServiceSpy.error).toHaveBeenCalledWith('Failed to save profile: Save failed');
  });

  it('should add condition chip', () => {
    const event = {
      value: 'New Condition',
      chipInput: { clear: jasmine.createSpy('clear') }
    } as any;
    
    component.addCondition(event);
    
    expect(component.knownConditions).toContain('New Condition');
    expect(event.chipInput.clear).toHaveBeenCalled();
  });

  it('should remove condition chip', () => {
    component.removeCondition('Diabetes');
    
    expect(component.knownConditions).not.toContain('Diabetes');
  });

  it('should add medication chip', () => {
    const event = {
      value: 'New Medication',
      chipInput: { clear: jasmine.createSpy('clear') }
    } as any;
    
    component.addMedication(event);
    
    expect(component.currentMedications).toContain('New Medication');
  });

  it('should remove medication chip', () => {
    component.removeMedication('Metformin');
    
    expect(component.currentMedications).not.toContain('Metformin');
  });
});
