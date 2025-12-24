import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { MetricsService, MetricDataPoint } from './metrics.service';
import { environment } from '../../../../environments/environment';

describe('MetricsService', () => {
  let service: MetricsService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [MetricsService]
    });
    service = TestBed.inject(MetricsService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  describe('getMetricNames', () => {
    it('should return array of metric names', (done) => {
      const mockNames = ['Glucose', 'Cholesterol', 'HDL'];

      service.getMetricNames().subscribe(names => {
        expect(names).toEqual(mockNames);
        done();
      });

      const req = httpMock.expectOne(`${environment.apiUrl}/analytics/metrics/summary`);
      req.flush({ success: true, data: { metricNames: mockNames } });
    });

    it('should return empty array on error', (done) => {
      service.getMetricNames().subscribe(names => {
        expect(names).toEqual([]);
        done();
      });

      const req = httpMock.expectOne(`${environment.apiUrl}/analytics/metrics/summary`);
      req.error(new ErrorEvent('Network error'));
    });
  });

  describe('getMetricTrend', () => {
    it('should return trend data for metric', (done) => {
      const mockData: MetricDataPoint[] = [
        {
          id: '1',
          metricName: 'Glucose',
          value: 95,
          unit: 'mg/dL',
          referenceMin: 70,
          referenceMax: 100,
          status: 'NORMAL',
          recordedDate: '2024-01-01'
        }
      ];

      service.getMetricTrend('Glucose').subscribe(data => {
        expect(data.length).toBe(1);
        expect(data[0].metricName).toBe('Glucose');
        done();
      });

      const req = httpMock.expectOne(`${environment.apiUrl}/analytics/metrics/Glucose/trend`);
      req.flush({ success: true, data: mockData });
    });

    it('should include date parameters when provided', (done) => {
      const startDate = new Date('2024-01-01');
      const endDate = new Date('2024-01-31');

      service.getMetricTrend('Glucose', startDate, endDate).subscribe(() => done());

      const req = httpMock.expectOne(
        request => request.url.includes('/analytics/metrics/Glucose/trend') &&
                   request.params.get('startDate') === '2024-01-01' &&
                   request.params.get('endDate') === '2024-01-31'
      );
      req.flush({ success: true, data: [] });
    });

    it('should return empty array on error', (done) => {
      service.getMetricTrend('Glucose').subscribe(data => {
        expect(data).toEqual([]);
        done();
      });

      const req = httpMock.expectOne(`${environment.apiUrl}/analytics/metrics/Glucose/trend`);
      req.error(new ErrorEvent('Network error'));
    });
  });

  describe('calculateDateRange', () => {
    it('should calculate 30 day range', () => {
      const result = service.calculateDateRange('30d');
      expect(result.startDate).toBeTruthy();
      expect(result.endDate).toBeTruthy();
      
      const diffDays = Math.round(
        (result.endDate.getTime() - result.startDate!.getTime()) / (1000 * 60 * 60 * 24)
      );
      expect(diffDays).toBeCloseTo(30, 0);
    });

    it('should calculate 90 day range', () => {
      const result = service.calculateDateRange('90d');
      expect(result.startDate).toBeTruthy();
      
      const diffDays = Math.round(
        (result.endDate.getTime() - result.startDate!.getTime()) / (1000 * 60 * 60 * 24)
      );
      expect(diffDays).toBeCloseTo(90, 0);
    });

    it('should calculate 1 year range', () => {
      const result = service.calculateDateRange('1y');
      expect(result.startDate).toBeTruthy();
      
      const diffDays = Math.round(
        (result.endDate.getTime() - result.startDate!.getTime()) / (1000 * 60 * 60 * 24)
      );
      expect(diffDays).toBeGreaterThan(360);
    });

    it('should return null startDate for all time', () => {
      const result = service.calculateDateRange('all');
      expect(result.startDate).toBeNull();
      expect(result.endDate).toBeTruthy();
    });
  });
});
