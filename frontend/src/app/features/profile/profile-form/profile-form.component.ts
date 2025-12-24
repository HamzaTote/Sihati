import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatCardModule } from '@angular/material/card';
import { COMMA, ENTER } from '@angular/cdk/keycodes';
import { MatChipInputEvent } from '@angular/material/chips';
import { ProfileService, HealthProfile, UpdateProfileRequest } from '../../../core/services/profile.service';
import { NotificationService } from '../../../core/services/notification.service';

@Component({
  selector: 'app-profile-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatDatepickerModule,
    MatNativeDateModule,
    MatButtonModule,
    MatChipsModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatCardModule
  ],
  templateUrl: './profile-form.component.html',
  styleUrl: './profile-form.component.scss'
})
export class ProfileFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private profileService = inject(ProfileService);
  private notificationService = inject(NotificationService);

  profileForm: FormGroup;
  isLoading = signal(false);
  isSaving = signal(false);

  // Chip input configuration
  readonly separatorKeyCodes = [ENTER, COMMA] as const;
  knownConditions: string[] = [];
  currentMedications: string[] = [];

  sexOptions = [
    { value: 'male', label: 'Male' },
    { value: 'female', label: 'Female' },
    { value: 'other', label: 'Other' }
  ];

  constructor() {
    this.profileForm = this.fb.group({
      dateOfBirth: [null],
      sex: ['']
    });
  }

  ngOnInit(): void {
    this.loadProfile();
  }

  loadProfile(): void {
    this.isLoading.set(true);
    this.profileService.getProfile().subscribe({
      next: (profile) => {
        this.populateForm(profile);
        this.isLoading.set(false);
      },
      error: (err: Error) => {
        this.notificationService.error('Failed to load profile: ' + err.message);
        this.isLoading.set(false);
      }
    });
  }

  private populateForm(profile: HealthProfile): void {
    this.profileForm.patchValue({
      dateOfBirth: profile.dateOfBirth ? new Date(profile.dateOfBirth) : null,
      sex: profile.sex || ''
    });
    this.knownConditions = profile.knownConditions || [];
    this.currentMedications = profile.currentMedications || [];
  }

  onSubmit(): void {
    if (this.isSaving()) return;

    this.isSaving.set(true);
    const formValue = this.profileForm.value;

    const request: UpdateProfileRequest = {
      dateOfBirth: formValue.dateOfBirth 
        ? this.formatDate(formValue.dateOfBirth) 
        : null,
      sex: formValue.sex || null,
      knownConditions: this.knownConditions,
      currentMedications: this.currentMedications
    };

    this.profileService.updateProfile(request).subscribe({
      next: () => {
        this.notificationService.success('Profile saved successfully');
        this.isSaving.set(false);
      },
      error: (err: Error) => {
        this.notificationService.error('Failed to save profile: ' + err.message);
        this.isSaving.set(false);
      }
    });
  }

  private formatDate(date: Date): string {
    return date.toISOString().split('T')[0];
  }

  // Chip input handlers for conditions
  addCondition(event: MatChipInputEvent): void {
    const value = (event.value || '').trim();
    if (value && !this.knownConditions.includes(value)) {
      this.knownConditions.push(value);
    }
    event.chipInput!.clear();
  }

  removeCondition(condition: string): void {
    const index = this.knownConditions.indexOf(condition);
    if (index >= 0) {
      this.knownConditions.splice(index, 1);
    }
  }

  // Chip input handlers for medications
  addMedication(event: MatChipInputEvent): void {
    const value = (event.value || '').trim();
    if (value && !this.currentMedications.includes(value)) {
      this.currentMedications.push(value);
    }
    event.chipInput!.clear();
  }

  removeMedication(medication: string): void {
    const index = this.currentMedications.indexOf(medication);
    if (index >= 0) {
      this.currentMedications.splice(index, 1);
    }
  }
}
