import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatChipsModule } from '@angular/material/chips';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MetricsService, MetricLatest } from '../../services/metrics.service';

@Component({
  selector: 'app-metrics-summary-table',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatTableModule,
    MatChipsModule,
    MatIconModule,
    MatProgressSpinnerModule
  ],
  template: `
    <div class="metrics-summary">
      <mat-card>
        <mat-card-header>
          <mat-card-title>My Health Metrics</mat-card-title>
        </mat-card-header>
        <mat-card-content>
          @if (loading) {
            <div class="loading-container">
              <mat-spinner diameter="48"></mat-spinner>
            </div>
          } @else if (metrics.length === 0) {
            <div class="empty-state">
              <mat-icon>analytics</mat-icon>
              <h3>No metrics tracked yet</h3>
              <p>Upload health documents to start tracking your metrics.</p>
            </div>
          } @else {
            <table mat-table [dataSource]="metrics">
              <ng-container matColumnDef="metricName">
                <th mat-header-cell *matHeaderCellDef>Metric Name</th>
                <td mat-cell *matCellDef="let metric">{{ metric.metricName }}</td>
              </ng-container>

              <ng-container matColumnDef="latestValue">
                <th mat-header-cell *matHeaderCellDef>Latest Value</th>
                <td mat-cell *matCellDef="let metric">{{ metric.latestValue }} {{ metric.unit }}</td>
              </ng-container>

              <ng-container matColumnDef="date">
                <th mat-header-cell *matHeaderCellDef>Date</th>
                <td mat-cell *matCellDef="let metric">{{ metric.date | date:'MMM d, yyyy' }}</td>
              </ng-container>

              <ng-container matColumnDef="status">
                <th mat-header-cell *matHeaderCellDef>Status</th>
                <td mat-cell *matCellDef="let metric">
                  <mat-chip [class]="'status-chip--' + metric.status.toLowerCase()">
                    {{ metric.status }}
                  </mat-chip>
                </td>
              </ng-container>

              <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
              <tr mat-row *matRowDef="let row; columns: displayedColumns;"></tr>
            </table>
          }
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .metrics-summary {
      padding: 24px;
      max-width: 1200px;
      margin: 0 auto;
    }

    mat-card-header {
      margin-bottom: 16px;
    }

    .loading-container {
      display: flex;
      justify-content: center;
      padding: 48px;
    }

    .empty-state {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 48px;
      text-align: center;

      mat-icon {
        font-size: 64px;
        width: 64px;
        height: 64px;
        color: rgba(0, 0, 0, 0.2);
        margin-bottom: 16px;
      }

      h3 {
        margin: 0 0 8px;
      }

      p {
        margin: 0;
        color: rgba(0, 0, 0, 0.6);
      }
    }

    table {
      width: 100%;
    }

    .status-chip {
      &--normal {
        background-color: #e8f5e9 !important;
        color: #2e7d32 !important;
      }

      &--borderline {
        background-color: #fff3e0 !important;
        color: #ef6c00 !important;
      }

      &--abnormal {
        background-color: #ffebee !important;
        color: #c62828 !important;
      }
    }
  `]
})
export class MetricsSummaryTableComponent implements OnInit {
  private metricsService = inject(MetricsService);
  private cdr = inject(ChangeDetectorRef);

  displayedColumns = ['metricName', 'latestValue', 'date', 'status'];
  metrics: MetricLatest[] = [];
  loading = true;

  ngOnInit(): void {
    this.loadMetrics();
  }

  private loadMetrics(): void {
    this.loading = true;
    this.metricsService.getLatestMetrics().subscribe({
      next: (metrics) => {
        this.metrics = metrics;
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }
}
