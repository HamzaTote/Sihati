import { Injectable, inject, PLATFORM_ID } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { MetricDataPoint } from './metrics.service';

@Injectable({
  providedIn: 'root'
})
export class ExportService {
  private platformId = inject(PLATFORM_ID);

  /**
   * Export metrics data to CSV and trigger download.
   */
  exportToCSV(metrics: MetricDataPoint[], filename?: string): void {
    if (!isPlatformBrowser(this.platformId)) {
      return;
    }

    if (metrics.length === 0) {
      return;
    }

    const csvContent = this.generateCSV(metrics);
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    
    const link = document.createElement('a');
    link.setAttribute('href', url);
    link.setAttribute('download', filename || this.generateFilename());
    link.style.visibility = 'hidden';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
  }

  /**
   * Generate CSV string from metrics data.
   */
  generateCSV(metrics: MetricDataPoint[]): string {
    const headers = ['Date', 'Metric Name', 'Value', 'Unit', 'Status', 'Reference Min', 'Reference Max'];
    const rows = metrics.map(m => [
      m.recordedDate,
      m.metricName,
      m.value.toString(),
      m.unit,
      m.status,
      m.referenceMin?.toString() || '',
      m.referenceMax?.toString() || ''
    ]);

    const csvRows = [
      headers.join(','),
      ...rows.map(row => row.map(cell => this.escapeCSV(cell)).join(','))
    ];

    return csvRows.join('\n');
  }

  private escapeCSV(value: string): string {
    if (value.includes(',') || value.includes('"') || value.includes('\n')) {
      return `"${value.replace(/"/g, '""')}"`;
    }
    return value;
  }

  private generateFilename(): string {
    const date = new Date().toISOString().split('T')[0];
    return `sihati-metrics-${date}.csv`;
  }
}
