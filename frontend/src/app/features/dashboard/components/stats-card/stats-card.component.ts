import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

@Component({
  selector: 'app-stats-card',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatIconModule, MatProgressSpinnerModule],
  template: `
    <mat-card class="stats-card" [class]="'stats-card--' + color">
      <mat-card-content>
        @if (loading) {
          <div class="stats-card__loading">
            <mat-spinner diameter="32"></mat-spinner>
          </div>
        } @else {
          <div class="stats-card__content">
            <div class="stats-card__icon">
              <mat-icon>{{ icon }}</mat-icon>
            </div>
            <div class="stats-card__info">
              <span class="stats-card__value">{{ value }}</span>
              <span class="stats-card__title">{{ title }}</span>
            </div>
          </div>
        }
      </mat-card-content>
    </mat-card>
  `,
  styles: [`
    .stats-card {
      height: 100%;
      min-height: 120px;
      
      &__loading {
        display: flex;
        align-items: center;
        justify-content: center;
        height: 80px;
      }
      
      &__content {
        display: flex;
        align-items: center;
        gap: 16px;
        padding: 8px;
      }
      
      &__icon {
        display: flex;
        align-items: center;
        justify-content: center;
        width: 56px;
        height: 56px;
        border-radius: 12px;
        background: rgba(0, 0, 0, 0.04);
        
        mat-icon {
          font-size: 28px;
          width: 28px;
          height: 28px;
        }
      }
      
      &__info {
        display: flex;
        flex-direction: column;
      }
      
      &__value {
        font-size: 28px;
        font-weight: 600;
        line-height: 1.2;
      }
      
      &__title {
        font-size: 14px;
        color: rgba(0, 0, 0, 0.6);
        margin-top: 4px;
      }
      
      &--primary .stats-card__icon {
        background: rgba(33, 150, 243, 0.1);
        color: #2196f3;
      }
      
      &--success .stats-card__icon {
        background: rgba(76, 175, 80, 0.1);
        color: #4caf50;
      }
      
      &--warning .stats-card__icon {
        background: rgba(255, 152, 0, 0.1);
        color: #ff9800;
      }
      
      &--info .stats-card__icon {
        background: rgba(156, 39, 176, 0.1);
        color: #9c27b0;
      }
    }
  `]
})
export class StatsCardComponent {
  @Input() title = '';
  @Input() value: number | string = 0;
  @Input() icon = 'info';
  @Input() color: 'primary' | 'success' | 'warning' | 'info' = 'primary';
  @Input() loading = false;
}
