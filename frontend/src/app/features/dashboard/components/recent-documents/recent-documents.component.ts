import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatListModule } from '@angular/material/list';
import { MatChipsModule } from '@angular/material/chips';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { RecentDocument } from '../../services/dashboard.service';

@Component({
  selector: 'app-recent-documents',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    MatCardModule,
    MatListModule,
    MatChipsModule,
    MatIconModule,
    MatButtonModule,
    MatProgressSpinnerModule
  ],
  template: `
    <mat-card class="recent-documents">
      <mat-card-header>
        <mat-card-title>Recent Documents</mat-card-title>
      </mat-card-header>
      <mat-card-content>
        @if (loading) {
          <div class="recent-documents__loading">
            <mat-spinner diameter="40"></mat-spinner>
          </div>
        } @else if (documents.length === 0) {
          <div class="recent-documents__empty">
            <mat-icon>description</mat-icon>
            <p>No documents uploaded yet</p>
            <a mat-stroked-button routerLink="/documents/upload">Upload your first document</a>
          </div>
        } @else {
          <mat-list>
            @for (doc of documents; track doc.id) {
              <mat-list-item class="recent-documents__item" [routerLink]="['/documents', doc.id]">
                <mat-icon matListItemIcon>description</mat-icon>
                <div matListItemTitle>{{ doc.filename }}</div>
                <div matListItemLine>{{ doc.createdAt | date:'MMM d, yyyy' }}</div>
                <mat-chip matListItemMeta [class]="'status-chip--' + doc.status.toLowerCase()">
                  {{ doc.status }}
                </mat-chip>
              </mat-list-item>
            }
          </mat-list>
        }
      </mat-card-content>
      @if (documents.length > 0) {
        <mat-card-actions align="end">
          <a mat-button routerLink="/documents">View All</a>
        </mat-card-actions>
      }
    </mat-card>
  `,
  styles: [`
    .recent-documents {
      height: 100%;
      
      &__loading {
        display: flex;
        align-items: center;
        justify-content: center;
        padding: 40px;
      }
      
      &__empty {
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 32px 16px;
        text-align: center;
        
        mat-icon {
          font-size: 48px;
          width: 48px;
          height: 48px;
          color: rgba(0, 0, 0, 0.3);
          margin-bottom: 16px;
        }
        
        p {
          color: rgba(0, 0, 0, 0.6);
          margin-bottom: 16px;
        }
      }
      
      &__item {
        cursor: pointer;
        
        &:hover {
          background: rgba(0, 0, 0, 0.04);
        }
      }
    }
    
    .status-chip {
      &--completed {
        background-color: #e8f5e9 !important;
        color: #2e7d32 !important;
      }
      
      &--processing {
        background-color: #fff3e0 !important;
        color: #ef6c00 !important;
      }
      
      &--failed {
        background-color: #ffebee !important;
        color: #c62828 !important;
      }
      
      &--uploaded {
        background-color: #e3f2fd !important;
        color: #1565c0 !important;
      }
    }
  `]
})
export class RecentDocumentsComponent {
  @Input() documents: RecentDocument[] = [];
  @Input() loading = false;
}
