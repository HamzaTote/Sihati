import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideZonelessChangeDetection } from '@angular/core';
import { MetricCardComponent } from './metric-card.component';
import { HealthMetric, MetricStatus } from '../../models/document.model';

describe('MetricCardComponent', () => {
  let component: MetricCardComponent;
  let fixture: ComponentFixture<MetricCardComponent>;

  const mockMetric: HealthMetric = {
    name: 'Hemoglobin',
    value: 14.5,
    unit: 'g/dL',
    referenceMin: 12.0,
    referenceMax: 17.5,
    status: MetricStatus.NORMAL,
    explanation: 'Hemoglobin carries oxygen in your blood.'
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MetricCardComponent],
      providers: [provideZonelessChangeDetection()]
    }).compileComponents();

    fixture = TestBed.createComponent(MetricCardComponent);
    component = fixture.componentInstance;
    component.metric = mockMetric;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render metric name', () => {
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.metric-name')?.textContent).toContain('Hemoglobin');
  });

  it('should render metric value and unit', () => {
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.value')?.textContent).toContain('14.5');
    expect(compiled.querySelector('.unit')?.textContent).toContain('g/dL');
  });

  it('should display reference range', () => {
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.range')?.textContent).toContain('12 - 17.5 g/dL');
  });

  it('should display explanation text', () => {
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.metric-explanation')?.textContent).toContain('Hemoglobin carries oxygen');
  });

  describe('status colors', () => {
    it('should apply green class for NORMAL status', async () => {
      fixture.componentRef.setInput('metric', { ...mockMetric, status: MetricStatus.NORMAL });
      fixture.detectChanges();
      await fixture.whenStable();
      expect(component.getStatusClass()).toBe('status-normal');
    });

    it('should apply yellow/amber class for BORDERLINE status', async () => {
      fixture.componentRef.setInput('metric', { ...mockMetric, status: MetricStatus.BORDERLINE });
      fixture.detectChanges();
      await fixture.whenStable();
      expect(component.getStatusClass()).toBe('status-borderline');
    });

    it('should apply red class for ABNORMAL status', async () => {
      fixture.componentRef.setInput('metric', { ...mockMetric, status: MetricStatus.ABNORMAL });
      fixture.detectChanges();
      await fixture.whenStable();
      expect(component.getStatusClass()).toBe('status-abnormal');
    });
  });

  describe('status icons', () => {
    it('should return check_circle for NORMAL', () => {
      component.metric = { ...mockMetric, status: MetricStatus.NORMAL };
      expect(component.getStatusIcon()).toBe('check_circle');
    });

    it('should return warning for BORDERLINE', () => {
      component.metric = { ...mockMetric, status: MetricStatus.BORDERLINE };
      expect(component.getStatusIcon()).toBe('warning');
    });

    it('should return error for ABNORMAL', () => {
      component.metric = { ...mockMetric, status: MetricStatus.ABNORMAL };
      expect(component.getStatusIcon()).toBe('error');
    });
  });

  describe('reference range formatting', () => {
    it('should show range when both min and max exist', () => {
      expect(component.getReferenceRange()).toBe('12 - 17.5 g/dL');
    });

    it('should show >= when only min exists', () => {
      component.metric = { ...mockMetric, referenceMin: 12.0, referenceMax: null };
      expect(component.getReferenceRange()).toBe('≥ 12 g/dL');
    });

    it('should show <= when only max exists', () => {
      component.metric = { ...mockMetric, referenceMin: null, referenceMax: 17.5 };
      expect(component.getReferenceRange()).toBe('≤ 17.5 g/dL');
    });

    it('should show N/A when neither exists', () => {
      component.metric = { ...mockMetric, referenceMin: null, referenceMax: null };
      expect(component.getReferenceRange()).toBe('N/A');
    });
  });
});
