import { Component, Input, Output, EventEmitter, PLATFORM_ID, inject } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-profile-prompt',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    MatCardModule,
    MatIconModule,
    MatButtonModule
  ],
  template: `
    @if (show && !dismissed) {
      <mat-card class="profile-prompt">
        <mat-card-content>
          <div class="profile-prompt__content">
            <mat-icon class="profile-prompt__icon">person_add</mat-icon>
            <div class="profile-prompt__text">
              <h3>Complete Your Health Profile</h3>
              <p>Add your health information to get personalized insights from your medical documents.</p>
            </div>
            <div class="profile-prompt__actions">
              <a mat-raised-button color="primary" routerLink="/profile">Complete Profile</a>
              <button mat-button (click)="dismiss()">Dismiss</button>
            </div>
          </div>
        </mat-card-content>
      </mat-card>
    }
  `,
  styles: [`
    .profile-prompt {
      background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
      border-left: 4px solid #2196f3;
      
      &__content {
        display: flex;
        align-items: center;
        gap: 16px;
        flex-wrap: wrap;
      }
      
      &__icon {
        font-size: 40px;
        width: 40px;
        height: 40px;
        color: #1976d2;
      }
      
      &__text {
        flex: 1;
        min-width: 200px;
        
        h3 {
          margin: 0 0 4px;
          font-size: 16px;
          font-weight: 500;
        }
        
        p {
          margin: 0;
          font-size: 14px;
          color: rgba(0, 0, 0, 0.7);
        }
      }
      
      &__actions {
        display: flex;
        gap: 8px;
        flex-wrap: wrap;
      }
    }
  `]
})
export class ProfilePromptComponent {
  private readonly STORAGE_KEY = 'sihati_profile_prompt_dismissed';
  private readonly platformId = inject(PLATFORM_ID);
  
  @Input() show = false;
  @Output() dismissedChange = new EventEmitter<void>();
  
  dismissed = false;

  constructor() {
    if (isPlatformBrowser(this.platformId)) {
      this.dismissed = localStorage.getItem(this.STORAGE_KEY) === 'true';
    }
  }

  dismiss(): void {
    this.dismissed = true;
    if (isPlatformBrowser(this.platformId)) {
      localStorage.setItem(this.STORAGE_KEY, 'true');
    }
    this.dismissedChange.emit();
  }
}
