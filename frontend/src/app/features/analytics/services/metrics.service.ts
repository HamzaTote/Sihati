import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map, catchError, of } from 'rxjs';
import { environment } from '../../../../environments/environment';

export interface MetricDataPoint {
  id: string;
  metricName: string;
  value: number;
  unit: string;
  referenceMin: number | null;
  referenceMax: number | null;
  status: 'NORMAL' | 'BORDERLINE' | 'ABNORMAL';
  recordedDate: string;
}

export interface MetricTrendData {
  metricName: string;
  unit: string;
  referenceMin: number | null;
  referenceMax: number | null;
  dataPoints: MetricDataPoint[];
}

export interface MetricSummary {
  metricNames: string[];
}

export interface MetricLatest {
  metricName: string;
  latestValue: number;
  unit: string;
  date: string;
  status: 'NORMAL' | 'BORDERLINE' | 'ABNORMAL';
  previousValue: number | null;
  trend: 'improving' | 'stable' | 'worsening';
}

export type DateRangeOption = '30d' | '90d' | '1y' | 'all';

interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data?: T;
  timestamp: string;
}

@Injectable({
  providedIn: 'root'
})
export class MetricsService {
  private http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/analytics`;

  /**
   * Get list of distinct metric names for the user.
   */
  getMetricNames(): Observable<string[]> {
    return this.http.get<ApiResponse<MetricSummary>>(`${this.apiUrl}/metrics/summary`).pipe(
      map(response => response.data?.metricNames || []),
      catchError(() => of([]))
    );
  }

  /**
   * Get metric trend data for a specific metric.
   */
  getMetricTrend(metricName: string, startDate?: Date, endDate?: Date): Observable<MetricDataPoint[]> {
    let params: Record<string, string> = {};
    
    if (startDate) {
      params['startDate'] = this.formatDate(startDate);
    }
    if (endDate) {
      params['endDate'] = this.formatDate(endDate);
    }

    return this.http.get<ApiResponse<MetricDataPoint[]>>(
      `${this.apiUrl}/metrics/${encodeURIComponent(metricName)}/trend`,
      { params }
    ).pipe(
      map(response => response.data || []),
      catchError(() => of([]))
    );
  }

  /**
   * Calculate date range based on option.
   */
  calculateDateRange(option: DateRangeOption): { startDate: Date | null; endDate: Date } {
    const endDate = new Date();
    let startDate: Date | null = null;

    switch (option) {
      case '30d':
        startDate = new Date();
        startDate.setDate(startDate.getDate() - 30);
        break;
      case '90d':
        startDate = new Date();
        startDate.setDate(startDate.getDate() - 90);
        break;
      case '1y':
        startDate = new Date();
        startDate.setFullYear(startDate.getFullYear() - 1);
        break;
      case 'all':
        startDate = null;
        break;
    }

    return { startDate, endDate };
  }

  /**
   * Get latest metrics for summary table.
   */
  getLatestMetrics(): Observable<MetricLatest[]> {
    return this.http.get<ApiResponse<MetricLatest[]>>(`${this.apiUrl}/metrics/latest`).pipe(
      map(response => response.data || []),
      catchError(() => of([]))
    );
  }

  /**
   * Get metrics for export with optional filters.
   */
  getMetricsForExport(
    metricNames?: string[],
    startDate?: Date,
    endDate?: Date
  ): Observable<MetricDataPoint[]> {
    let params: Record<string, string> = {};
    
    if (metricNames && metricNames.length > 0) {
      params['metricNames'] = metricNames.join(',');
    }
    if (startDate) {
      params['startDate'] = this.formatDate(startDate);
    }
    if (endDate) {
      params['endDate'] = this.formatDate(endDate);
    }

    return this.http.get<ApiResponse<MetricDataPoint[]>>(
      `${this.apiUrl}/metrics/export`,
      { params }
    ).pipe(
      map(response => response.data || []),
      catchError(() => of([]))
    );
  }

  private formatDate(date: Date): string {
    return date.toISOString().split('T')[0];
  }
}
