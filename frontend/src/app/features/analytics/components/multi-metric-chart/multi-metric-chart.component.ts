import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { NgxChartsModule, Color, ScaleType } from '@swimlane/ngx-charts';
import { forkJoin } from 'rxjs';
import { MetricsService, MetricDataPoint, DateRangeOption } from '../../services/metrics.service';

interface ChartSeries {
  name: string;
  series: { name: string; value: number }[];
}

@Component({
  selector: 'app-multi-metric-chart',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatCardModule,
    MatSelectModule,
    MatButtonToggleModule,
    MatProgressSpinnerModule,
    MatIconModule,
    MatChipsModule,
    NgxChartsModule
  ],
  template: `
    <div class="multi-metric-chart">
      <mat-card class="multi-metric-chart__controls">
        <mat-card-content>
          <div class="controls-row">
            <mat-form-field appearance="outline" class="metric-select">
              <mat-label>Select Metrics (max 5)</mat-label>
              <mat-select 
                [(value)]="selectedMetrics" 
                multiple 
                (selectionChange)="onMetricsChange()">
                @for (metric of availableMetrics; track metric) {
                  <mat-option 
                    [value]="metric" 
                    [disabled]="!selectedMetrics.includes(metric) && selectedMetrics.length >= 5">
                    {{ metric }}
                  </mat-option>
                }
              </mat-select>
            </mat-form-field>

            <mat-button-toggle-group [(value)]="selectedRange" (change)="onRangeChange()">
              <mat-button-toggle value="30d">30 Days</mat-button-toggle>
              <mat-button-toggle value="90d">90 Days</mat-button-toggle>
              <mat-button-toggle value="1y">1 Year</mat-button-toggle>
              <mat-button-toggle value="all">All Time</mat-button-toggle>
            </mat-button-toggle-group>
          </div>

          @if (selectedMetrics.length > 0) {
            <div class="selected-chips">
              @for (metric of selectedMetrics; track metric; let i = $index) {
                <mat-chip [style.background-color]="getMetricColor(i)">
                  {{ metric }}
                </mat-chip>
              }
            </div>
          }
        </mat-card-content>
      </mat-card>

      <mat-card class="multi-metric-chart__chart">
        <mat-card-content>
          @if (loading) {
            <div class="loading-container">
              <mat-spinner diameter="48"></mat-spinner>
              <p>Loading metrics...</p>
            </div>
          } @else if (chartData.length === 0) {
            <div class="empty-state">
              <mat-icon>compare_arrows</mat-icon>
              <h3>Select metrics to compare</h3>
              <p>Choose up to 5 metrics from the dropdown above to see them on the same chart.</p>
            </div>
          } @else {
            <div class="chart-container">
              <ngx-charts-line-chart
                [results]="chartData"
                [xAxis]="true"
                [yAxis]="true"
                [showXAxisLabel]="true"
                [showYAxisLabel]="true"
                [xAxisLabel]="'Date'"
                [yAxisLabel]="'Value'"
                [legend]="true"
                [legendTitle]="'Metrics'"
                [timeline]="false"
                [gradient]="false"
                [showGridLines]="true"
                [roundDomains]="true"
                [scheme]="colorScheme"
                [autoScale]="true">
              </ngx-charts-line-chart>
            </div>
          }
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .multi-metric-chart {
      padding: 24px;
      max-width: 1200px;
      margin: 0 auto;

      &__controls {
        margin-bottom: 24px;
      }

      &__chart {
        min-height: 400px;
      }
    }

    .controls-row {
      display: flex;
      flex-wrap: wrap;
      gap: 16px;
      align-items: center;
    }

    .metric-select {
      min-width: 250px;
    }

    .selected-chips {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      margin-top: 16px;

      mat-chip {
        color: white;
      }
    }

    .loading-container {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 80px 24px;

      p {
        margin-top: 16px;
        color: rgba(0, 0, 0, 0.6);
      }
    }

    .empty-state {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 80px 24px;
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
        color: rgba(0, 0, 0, 0.7);
      }

      p {
        margin: 0;
        color: rgba(0, 0, 0, 0.5);
      }
    }

    .chart-container {
      height: 400px;
    }
  `]
})
export class MultiMetricChartComponent implements OnInit {
  private metricsService = inject(MetricsService);
  private cdr = inject(ChangeDetectorRef);

  availableMetrics: string[] = [];
  selectedMetrics: string[] = [];
  selectedRange: DateRangeOption = '90d';
  loading = false;
  chartData: ChartSeries[] = [];

  private readonly colors = ['#5AA454', '#A10A28', '#C7B42C', '#1E90FF', '#9C27B0'];

  colorScheme: Color = {
    name: 'custom',
    selectable: true,
    group: ScaleType.Ordinal,
    domain: this.colors
  };

  ngOnInit(): void {
    this.loadAvailableMetrics();
  }

  private loadAvailableMetrics(): void {
    this.metricsService.getMetricNames().subscribe(names => {
      this.availableMetrics = names;
      this.cdr.markForCheck();
    });
  }

  onMetricsChange(): void {
    this.loadChartData();
  }

  onRangeChange(): void {
    this.loadChartData();
  }

  private loadChartData(): void {
    if (this.selectedMetrics.length === 0) {
      this.chartData = [];
      return;
    }

    this.loading = true;
    const { startDate, endDate } = this.metricsService.calculateDateRange(this.selectedRange);

    const requests = this.selectedMetrics.map(metric =>
      this.metricsService.getMetricTrend(metric, startDate || undefined, endDate)
    );

    forkJoin(requests).subscribe({
      next: (results) => {
        this.chartData = results.map((dataPoints, index) => ({
          name: this.selectedMetrics[index],
          series: dataPoints.map(point => ({
            name: this.formatDate(point.recordedDate),
            value: point.value
          }))
        })).filter(series => series.series.length > 0);
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.chartData = [];
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  getMetricColor(index: number): string {
    return this.colors[index % this.colors.length];
  }

  private formatDate(dateStr: string): string {
    const date = new Date(dateStr);
    return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric' });
  }
}
