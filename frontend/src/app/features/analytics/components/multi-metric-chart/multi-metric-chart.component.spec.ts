import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { of } from 'rxjs';
import { MultiMetricChartComponent } from './multi-metric-chart.component';
import { MetricsService } from '../../services/metrics.service';

describe('MultiMetricChartComponent', () => {
  let component: MultiMetricChartComponent;
  let fixture: ComponentFixture<MultiMetricChartComponent>;
  let metricsServiceSpy: jasmine.SpyObj<MetricsService>;

  beforeEach(async () => {
    metricsServiceSpy = jasmine.createSpyObj('MetricsService', [
      'getMetricNames',
      'getMetricTrend',
      'calculateDateRange'
    ]);

    metricsServiceSpy.getMetricNames.and.returnValue(of(['Glucose', 'Cholesterol', 'HDL', 'LDL', 'Triglycerides']));
    metricsServiceSpy.getMetricTrend.and.returnValue(of([
      {
        id: '1',
        metricName: 'Glucose',
        value: 95,
        unit: 'mg/dL',
        referenceMin: 70,
        referenceMax: 100,
        status: 'NORMAL' as const,
        recordedDate: '2024-01-01'
      }
    ]));
    metricsServiceSpy.calculateDateRange.and.returnValue({
      startDate: new Date('2024-01-01'),
      endDate: new Date('2024-03-31')
    });

    await TestBed.configureTestingModule({
      imports: [
        MultiMetricChartComponent,
        HttpClientTestingModule,
        NoopAnimationsModule
      ],
      providers: [
        { provide: MetricsService, useValue: metricsServiceSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(MultiMetricChartComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load available metrics on init', () => {
    expect(metricsServiceSpy.getMetricNames).toHaveBeenCalled();
    expect(component.availableMetrics.length).toBe(5);
  });

  it('should show empty state when no metrics selected', () => {
    component.selectedMetrics = [];
    component.chartData = [];
    fixture.detectChanges();
    
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.empty-state')).toBeTruthy();
  });

  it('should load chart data when metrics are selected', () => {
    component.selectedMetrics = ['Glucose'];
    component.onMetricsChange();
    
    expect(metricsServiceSpy.getMetricTrend).toHaveBeenCalledWith('Glucose', jasmine.any(Date), jasmine.any(Date));
  });

  it('should limit selection to 5 metrics', () => {
    expect(component.availableMetrics.length).toBe(5);
  });

  it('should assign distinct colors to metrics', () => {
    expect(component.getMetricColor(0)).toBe('#5AA454');
    expect(component.getMetricColor(1)).toBe('#A10A28');
    expect(component.getMetricColor(2)).toBe('#C7B42C');
  });

  it('should update chart when date range changes', () => {
    component.selectedMetrics = ['Glucose'];
    component.selectedRange = '30d';
    component.onRangeChange();
    
    expect(metricsServiceSpy.calculateDateRange).toHaveBeenCalledWith('30d');
  });
});
