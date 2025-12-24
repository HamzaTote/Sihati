import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatIconModule } from '@angular/material/icon';
import { NgxChartsModule, Color, ScaleType } from '@swimlane/ngx-charts';
import { MetricsService, MetricDataPoint, DateRangeOption } from '../../services/metrics.service';

interface ChartDataPoint {
  name: string;
  value: number;
  extra?: {
    status: string;
    unit: string;
    date: string;
  };
}

interface ChartSeries {
  name: string;
  series: ChartDataPoint[];
}

@Component({
  selector: 'app-metrics-timeline',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatCardModule,
    MatSelectModule,
    MatButtonToggleModule,
    MatProgressSpinnerModule,
    MatIconModule,
    NgxChartsModule
  ],
  template: `
    <div class="metrics-timeline">
      <mat-card class="metrics-timeline__controls">
        <mat-card-content>
          <div class="controls-row">
            <mat-form-field appearance="outline" class="metric-select">
              <mat-label>Select Metric</mat-label>
              <mat-select [(value)]="selectedMetric" (selectionChange)="onMetricChange()">
                @for (metric of metricNames; track metric) {
                  <mat-option [value]="metric">{{ metric }}</mat-option>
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
        </mat-card-content>
      </mat-card>

      <mat-card class="metrics-timeline__chart">
        <mat-card-content>
          @if (loading) {
            <div class="loading-container">
              <mat-spinner diameter="48"></mat-spinner>
              <p>Loading metrics...</p>
            </div>
          } @else if (chartData.length === 0 || chartData[0].series.length === 0) {
            <div class="empty-state">
              <mat-icon>show_chart</mat-icon>
              <h3>No data available</h3>
              <p>No data available for {{ selectedMetric || 'this metric' }} in the selected time range.</p>
              <p class="hint">Upload health documents to start tracking your metrics.</p>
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
                [yAxisLabel]="yAxisLabel"
                [timeline]="false"
                [gradient]="false"
                [showGridLines]="true"
                [roundDomains]="true"
                [tooltipDisabled]="false"
                [scheme]="colorScheme"
                [autoScale]="true"
                (select)="onDataPointSelect($event)">
              </ngx-charts-line-chart>
              
              @if (referenceMin !== null && referenceMax !== null) {
                <div class="reference-legend">
                  <span class="reference-badge normal">Normal: {{ referenceMin }} - {{ referenceMax }} {{ unit }}</span>
                </div>
              }
            </div>
          }
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .metrics-timeline {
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
      min-width: 200px;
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

      .hint {
        margin-top: 16px;
        font-size: 14px;
      }
    }

    .chart-container {
      height: 400px;
      position: relative;
    }

    .reference-legend {
      display: flex;
      justify-content: center;
      margin-top: 16px;
    }

    .reference-badge {
      padding: 4px 12px;
      border-radius: 16px;
      font-size: 12px;
      
      &.normal {
        background: rgba(76, 175, 80, 0.1);
        color: #2e7d32;
      }
    }
  `]
})
export class MetricsTimelineComponent implements OnInit {
  private metricsService = inject(MetricsService);
  private route = inject(ActivatedRoute);
  private cdr = inject(ChangeDetectorRef);

  metricNames: string[] = [];
  selectedMetric = '';
  selectedRange: DateRangeOption = '90d';
  loading = false;

  chartData: ChartSeries[] = [];
  referenceMin: number | null = null;
  referenceMax: number | null = null;
  unit = '';
  yAxisLabel = 'Value';

  colorScheme: Color = {
    name: 'custom',
    selectable: true,
    group: ScaleType.Ordinal,
    domain: ['#2196f3']
  };

  ngOnInit(): void {
    this.loadMetricNames();
    
    this.route.queryParams.subscribe(params => {
      if (params['metric']) {
        this.selectedMetric = params['metric'];
        this.loadChartData();
      }
    });
  }

  private loadMetricNames(): void {
    this.metricsService.getMetricNames().subscribe(names => {
      this.metricNames = names;
      if (names.length > 0 && !this.selectedMetric) {
        this.selectedMetric = names[0];
        this.loadChartData();
      }
      this.cdr.markForCheck();
    });
  }

  onMetricChange(): void {
    this.loadChartData();
  }

  onRangeChange(): void {
    this.loadChartData();
  }

  private loadChartData(): void {
    if (!this.selectedMetric) return;

    this.loading = true;
    const { startDate, endDate } = this.metricsService.calculateDateRange(this.selectedRange);

    this.metricsService.getMetricTrend(
      this.selectedMetric,
      startDate || undefined,
      endDate
    ).subscribe({
      next: (dataPoints) => {
        this.processChartData(dataPoints);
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

  private processChartData(dataPoints: MetricDataPoint[]): void {
    if (dataPoints.length === 0) {
      this.chartData = [];
      return;
    }

    const firstPoint = dataPoints[0];
    this.unit = firstPoint.unit;
    this.referenceMin = firstPoint.referenceMin;
    this.referenceMax = firstPoint.referenceMax;
    this.yAxisLabel = `${this.selectedMetric} (${this.unit})`;

    const series: ChartDataPoint[] = dataPoints.map(point => ({
      name: this.formatDate(point.recordedDate),
      value: point.value,
      extra: {
        status: point.status,
        unit: point.unit,
        date: point.recordedDate
      }
    }));

    this.chartData = [{
      name: this.selectedMetric,
      series
    }];

    this.updateColorScheme(dataPoints);
  }

  private updateColorScheme(dataPoints: MetricDataPoint[]): void {
    const hasAbnormal = dataPoints.some(p => p.status === 'ABNORMAL');
    const hasBorderline = dataPoints.some(p => p.status === 'BORDERLINE');

    if (hasAbnormal) {
      this.colorScheme = { ...this.colorScheme, domain: ['#f44336'] };
    } else if (hasBorderline) {
      this.colorScheme = { ...this.colorScheme, domain: ['#ff9800'] };
    } else {
      this.colorScheme = { ...this.colorScheme, domain: ['#4caf50'] };
    }
  }

  private formatDate(dateStr: string): string {
    const date = new Date(dateStr);
    return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric' });
  }

  onDataPointSelect(event: unknown): void {
    // Handle data point click if needed
  }
}
