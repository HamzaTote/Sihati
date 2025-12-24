import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, forkJoin, map, catchError, of } from 'rxjs';
import { environment } from '../../../../environments/environment';

export interface DocumentStats {
  totalDocuments: number;
  documentsThisMonth: number;
  documentsByStatus: Record<string, number>;
}

export interface DashboardStats {
  totalDocuments: number;
  documentsThisMonth: number;
  trackedMetricsCount: number;
}

export interface RecentDocument {
  id: string;
  filename: string;
  status: string;
  createdAt: string;
}

export interface MetricSummary {
  metricNames: string[];
}

interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data?: T;
  timestamp: string;
}

interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

@Injectable({
  providedIn: 'root'
})
export class DashboardService {
  private http = inject(HttpClient);
  private readonly documentsUrl = `${environment.apiUrl}/documents`;
  private readonly analyticsUrl = `${environment.apiUrl}/analytics`;

  /**
   * Get dashboard statistics combining document and metrics data.
   */
  getDashboardStats(): Observable<DashboardStats> {
    return forkJoin({
      documentStats: this.getDocumentStats(),
      metricSummary: this.getMetricSummary()
    }).pipe(
      map(({ documentStats, metricSummary }) => ({
        totalDocuments: documentStats.totalDocuments,
        documentsThisMonth: documentStats.documentsThisMonth,
        trackedMetricsCount: metricSummary.metricNames.length
      }))
    );
  }

  /**
   * Get document statistics from backend.
   */
  private getDocumentStats(): Observable<DocumentStats> {
    return this.http.get<ApiResponse<DocumentStats>>(`${this.documentsUrl}/stats`).pipe(
      map(response => response.data!),
      catchError(() => of({
        totalDocuments: 0,
        documentsThisMonth: 0,
        documentsByStatus: {}
      }))
    );
  }

  /**
   * Get metric summary (distinct metric names).
   */
  private getMetricSummary(): Observable<MetricSummary> {
    return this.http.get<ApiResponse<MetricSummary>>(`${this.analyticsUrl}/metrics/summary`).pipe(
      map(response => response.data!),
      catchError(() => of({ metricNames: [] }))
    );
  }

  /**
   * Get recent documents for dashboard display.
   * @param limit Number of documents to fetch
   */
  getRecentDocuments(limit: number = 5): Observable<RecentDocument[]> {
    return this.http.get<ApiResponse<PageResponse<RecentDocument>>>(
      this.documentsUrl,
      { params: { page: '0', size: limit.toString(), sortBy: 'createdAt', sortDir: 'desc' } }
    ).pipe(
      map(response => response.data?.content || []),
      catchError(() => of([]))
    );
  }

  /**
   * Check if user's health profile is complete.
   */
  getProfileCompletionStatus(): Observable<boolean> {
    return this.http.get<ApiResponse<{ dateOfBirth: string | null; sex: string | null }>>(
      `${environment.apiUrl}/users/profile`
    ).pipe(
      map(response => {
        const profile = response.data;
        return !!(profile?.dateOfBirth && profile?.sex);
      }),
      catchError(() => of(false))
    );
  }
}
