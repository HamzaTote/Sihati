import { TestBed } from '@angular/core/testing';
import { ExportService } from './export.service';
import { MetricDataPoint } from './metrics.service';

describe('ExportService', () => {
  let service: ExportService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [ExportService]
    });
    service = TestBed.inject(ExportService);
  });

  it('should create', () => {
    expect(service).toBeTruthy();
  });

  describe('generateCSV', () => {
    it('should generate valid CSV with headers', () => {
      const metrics: MetricDataPoint[] = [
        {
          id: '1',
          metricName: 'Glucose',
          value: 95,
          unit: 'mg/dL',
          referenceMin: 70,
          referenceMax: 100,
          status: 'NORMAL',
          recordedDate: '2024-01-15'
        }
      ];

      const csv = service.generateCSV(metrics);
      const lines = csv.split('\n');

      expect(lines[0]).toBe('Date,Metric Name,Value,Unit,Status,Reference Min,Reference Max');
      expect(lines[1]).toBe('2024-01-15,Glucose,95,mg/dL,NORMAL,70,100');
    });

    it('should handle empty reference values', () => {
      const metrics: MetricDataPoint[] = [
        {
          id: '1',
          metricName: 'Test',
          value: 50,
          unit: 'units',
          referenceMin: null,
          referenceMax: null,
          status: 'NORMAL',
          recordedDate: '2024-01-01'
        }
      ];

      const csv = service.generateCSV(metrics);
      const lines = csv.split('\n');

      expect(lines[1]).toBe('2024-01-01,Test,50,units,NORMAL,,');
    });

    it('should escape values with commas', () => {
      const metrics: MetricDataPoint[] = [
        {
          id: '1',
          metricName: 'Test, with comma',
          value: 50,
          unit: 'units',
          referenceMin: null,
          referenceMax: null,
          status: 'NORMAL',
          recordedDate: '2024-01-01'
        }
      ];

      const csv = service.generateCSV(metrics);
      expect(csv).toContain('"Test, with comma"');
    });

    it('should handle multiple metrics', () => {
      const metrics: MetricDataPoint[] = [
        {
          id: '1',
          metricName: 'Glucose',
          value: 95,
          unit: 'mg/dL',
          referenceMin: 70,
          referenceMax: 100,
          status: 'NORMAL',
          recordedDate: '2024-01-15'
        },
        {
          id: '2',
          metricName: 'Cholesterol',
          value: 180,
          unit: 'mg/dL',
          referenceMin: 0,
          referenceMax: 200,
          status: 'NORMAL',
          recordedDate: '2024-01-15'
        }
      ];

      const csv = service.generateCSV(metrics);
      const lines = csv.split('\n');

      expect(lines.length).toBe(3);
    });
  });
});
