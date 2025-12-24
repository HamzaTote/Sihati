import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { of } from 'rxjs';
import { MetricsSummaryTableComponent } from './metrics-summary-table.component';
import { MetricsService } from '../../services/metrics.service';
import { ExportService } from '../../services/export.service';

describe('MetricsSummaryTableComponent', () => {
  let component: MetricsSummaryTableComponent;
  let fixture: ComponentFixture<MetricsSummaryTableComponent>;
  let metricsServiceSpy: jasmine.SpyObj<MetricsService>;
  let exportServiceSpy: jasmine.SpyObj<ExportService>;

  beforeEach(async () => {
    metricsServiceSpy = jasmine.createSpyObj('MetricsService', [
      'getLatestMetrics',
      'getMetricsForExport'
    ]);
    exportServiceSpy = jasmine.createSpyObj('ExportService', ['exportToCSV']);

    metricsServiceSpy.getLatestMetrics.and.returnValue(of([
      {
        metricName: 'Glucose',
        latestValue: 95,
        unit: 'mg/dL',
        date: '2024-01-15',
        status: 'NORMAL' as const,
        previousValue: 90,
        trend: 'stable' as const
      },
      {
        metricName: 'Cholesterol',
        latestValue: 180,
        unit: 'mg/dL',
        date: '2024-01-15',
        status: 'NORMAL' as const,
        previousValue: 190,
        trend: 'improving' as const
      }
    ]));

    await TestBed.configureTestingModule({
      imports: [
        MetricsSummaryTableComponent,
        HttpClientTestingModule,
        RouterTestingModule,
        NoopAnimationsModule
      ],
      providers: [
        { provide: MetricsService, useValue: metricsServiceSpy },
        { provide: ExportService, useValue: exportServiceSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(MetricsSummaryTableComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load metrics on init', () => {
    expect(metricsServiceSpy.getLatestMetrics).toHaveBeenCalled();
    expect(component.metrics.length).toBe(2);
  });

  it('should display all columns', () => {
    expect(component.displayedColumns).toContain('metricName');
    expect(component.displayedColumns).toContain('latestValue');
    expect(component.displayedColumns).toContain('date');
    expect(component.displayedColumns).toContain('status');
    expect(component.displayedColumns).toContain('trend');
  });

  it('should return correct trend icon', () => {
    expect(component.getTrendIcon('improving')).toBe('↑');
    expect(component.getTrendIcon('worsening')).toBe('↓');
    expect(component.getTrendIcon('stable')).toBe('→');
  });

  it('should sort data by metric name', () => {
    component.sortData({ active: 'metricName', direction: 'asc' });
    expect(component.sortedMetrics[0].metricName).toBe('Cholesterol');
  });

  it('should toggle all rows selection', () => {
    component.toggleAllRows();
    expect(component.selection.selected.length).toBe(2);
    
    component.toggleAllRows();
    expect(component.selection.selected.length).toBe(0);
  });

  it('should show empty state when no metrics', () => {
    component.metrics = [];
    component.loading = false;
    fixture.detectChanges();
    
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.empty-state')).toBeTruthy();
  });
});
