import { Component, OnInit, inject, signal, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { HttpEventType } from '@angular/common/http';
import { AuthService } from '../../../../core/services/auth.service';
import { DocumentService } from '../../../../core/services/document.service';
import { DashboardService, DashboardStats, RecentDocument } from '../../services/dashboard.service';
import { StatsCardComponent } from '../stats-card/stats-card.component';
import { RecentDocumentsComponent } from '../recent-documents/recent-documents.component';
import { QuickUploadComponent } from '../quick-upload/quick-upload.component';
import { ProfilePromptComponent } from '../profile-prompt/profile-prompt.component';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    MatSnackBarModule,
    StatsCardComponent,
    RecentDocumentsComponent,
    QuickUploadComponent,
    ProfilePromptComponent
  ],
  template: `
    <div class="dashboard">
      <header class="dashboard__header">
        <h1>Welcome back{{ userName ? ', ' + userName : '' }}!</h1>
        <p>Here's an overview of your health documents and metrics.</p>
      </header>

      <app-profile-prompt 
        [show]="!profileComplete" 
        (dismissedChange)="onProfilePromptDismissed()">
      </app-profile-prompt>

      <section class="dashboard__stats">
        <app-stats-card
          title="Total Documents"
          [value]="stats?.totalDocuments ?? 0"
          icon="description"
          color="primary"
          [loading]="loadingStats">
        </app-stats-card>
        
        <app-stats-card
          title="This Month"
          [value]="stats?.documentsThisMonth ?? 0"
          icon="calendar_today"
          color="success"
          [loading]="loadingStats">
        </app-stats-card>
        
        <app-stats-card
          title="Tracked Metrics"
          [value]="stats?.trackedMetricsCount ?? 0"
          icon="analytics"
          color="info"
          [loading]="loadingStats">
        </app-stats-card>
      </section>

      <section class="dashboard__content">
        <div class="dashboard__recent">
          <app-recent-documents 
            [documents]="recentDocuments" 
            [loading]="loadingDocuments">
          </app-recent-documents>
        </div>
        
        <div class="dashboard__upload">
          <app-quick-upload 
            (fileSelected)="onFileSelected($event)">
          </app-quick-upload>
        </div>
      </section>
    </div>
  `,
  styles: [`
    .dashboard {
      padding: 24px;
      max-width: 1200px;
      margin: 0 auto;
      
      &__header {
        margin-bottom: 24px;
        
        h1 {
          margin: 0 0 8px;
          font-size: 28px;
          font-weight: 500;
        }
        
        p {
          margin: 0;
          color: rgba(0, 0, 0, 0.6);
        }
      }
      
      &__stats {
        display: grid;
        grid-template-columns: 1fr;
        gap: 16px;
        margin-bottom: 24px;
        
        @media (min-width: 768px) {
          grid-template-columns: repeat(2, 1fr);
        }
        
        @media (min-width: 1024px) {
          grid-template-columns: repeat(3, 1fr);
        }
      }
      
      &__content {
        display: grid;
        grid-template-columns: 1fr;
        gap: 24px;
        
        @media (min-width: 768px) {
          grid-template-columns: 2fr 1fr;
        }
      }
      
      &__recent, &__upload {
        min-width: 0;
      }
    }
    
    app-profile-prompt {
      display: block;
      margin-bottom: 24px;
    }
  `]
})
export class DashboardComponent implements OnInit {
  private dashboardService = inject(DashboardService);
  private authService = inject(AuthService);
  private documentService = inject(DocumentService);
  private snackBar = inject(MatSnackBar);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  userName = '';
  stats: DashboardStats | null = null;
  recentDocuments: RecentDocument[] = [];
  profileComplete = true;
  loadingStats = true;
  loadingDocuments = true;

  ngOnInit(): void {
    this.loadUserName();
    this.loadDashboardData();
  }

  private loadUserName(): void {
    // Extract name from JWT or fetch from API
    // For now, we'll leave it empty and it will show "Welcome back!"
  }

  private loadDashboardData(): void {
    this.loadingStats = true;
    this.loadingDocuments = true;

    this.dashboardService.getDashboardStats().subscribe({
      next: (stats) => {
        this.stats = stats;
        this.loadingStats = false;
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.loadingStats = false;
        this.cdr.markForCheck();
      }
    });

    this.dashboardService.getRecentDocuments(5).subscribe({
      next: (documents) => {
        this.recentDocuments = documents;
        this.loadingDocuments = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.loadingDocuments = false;
        this.cdr.markForCheck();
      }
    });

    this.dashboardService.getProfileCompletionStatus().subscribe({
      next: (complete) => {
        this.profileComplete = complete;
        this.cdr.markForCheck();
      }
    });
  }

  onFileSelected(file: File): void {
    this.documentService.uploadDocument(file).subscribe({
      next: (event) => {
        if (event.type === HttpEventType.Response) {
          this.snackBar.open('Document uploaded successfully!', 'Close', { duration: 3000 });
          this.loadDashboardData();
          if (event.body?.data?.id) {
            this.router.navigate(['/documents', event.body.data.id]);
          }
        }
      },
      error: (error) => {
        this.snackBar.open('Upload failed: ' + error.message, 'Close', { duration: 5000 });
      }
    });
  }

  onProfilePromptDismissed(): void {
    // Profile prompt was dismissed
  }
}
