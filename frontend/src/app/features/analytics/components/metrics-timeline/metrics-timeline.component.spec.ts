import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { of } from 'rxjs';
import { MetricsTimelineComponent } from './metrics-timeline.component';
import { MetricsService } from '../../services/metrics.service';

describe('MetricsTimelineComponent', () => {
  let component: MetricsTimelineComponent;
  let fixture: ComponentFixture<MetricsTimelineComponent>;
  let metricsServiceSpy: jasmine.SpyObj<MetricsService>;

  beforeEach(async () => {
    metricsServiceSpy = jasmine.createSpyObj('MetricsService', [
      'getMetricNames',
      'getMetricTrend',
      'calculateDateRange'
    ]);

    metricsServiceSpy.getMetricNames.and.returnValue(of(['Glucose', 'Cholesterol']));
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
        MetricsTimelineComponent,
        HttpClientTestingModule,
        RouterTestingModule,
        NoopAnimationsModule
      ],
      providers: [
        { provide: MetricsService, useValue: metricsServiceSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(MetricsTimelineComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load metric names on init', () => {
    expect(metricsServiceSpy.getMetricNames).toHaveBeenCalled();
    expect(component.metricNames).toEqual(['Glucose', 'Cholesterol']);
  });

  it('should select first metric by default', () => {
    expect(component.selectedMetric).toBe('Glucose');
  });

  it('should load chart data when metric is selected', () => {
    expect(metricsServiceSpy.getMetricTrend).toHaveBeenCalled();
    expect(component.chartData.length).toBeGreaterThan(0);
  });

  it('should update chart when metric changes', () => {
    component.selectedMetric = 'Cholesterol';
    component.onMetricChange();
    expect(metricsServiceSpy.getMetricTrend).toHaveBeenCalledWith('Cholesterol', jasmine.any(Date), jasmine.any(Date));
  });

  it('should update chart when date range changes', () => {
    component.selectedRange = '30d';
    component.onRangeChange();
    expect(metricsServiceSpy.calculateDateRange).toHaveBeenCalledWith('30d');
  });

  it('should show loading spinner while fetching', () => {
    component.loading = true;
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('mat-spinner')).toBeTruthy();
  });

  it('should show empty state when no data', () => {
    metricsServiceSpy.getMetricTrend.and.returnValue(of([]));
    component.chartData = [];
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.empty-state')).toBeTruthy();
  });

  it('should display reference range when available', () => {
    component.referenceMin = 70;
    component.referenceMax = 100;
    component.unit = 'mg/dL';
    component.chartData = [{
      name: 'Glucose',
      series: [{ name: 'Jan 1', value: 95 }]
    }];
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.reference-legend')).toBeTruthy();
  });
});
