import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { DashboardService, DashboardStats, RecentDocument } from './dashboard.service';
import { environment } from '../../../../environments/environment';

describe('DashboardService', () => {
  let service: DashboardService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [DashboardService]
    });
    service = TestBed.inject(DashboardService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  describe('getDashboardStats', () => {
    it('should return combined stats from documents and analytics', (done) => {
      service.getDashboardStats().subscribe((stats: DashboardStats) => {
        expect(stats.totalDocuments).toBe(10);
        expect(stats.documentsThisMonth).toBe(3);
        expect(stats.trackedMetricsCount).toBe(5);
        done();
      });

      const docReq = httpMock.expectOne(`${environment.apiUrl}/documents/stats`);
      docReq.flush({
        success: true,
        data: { totalDocuments: 10, documentsThisMonth: 3, documentsByStatus: {} }
      });

      const analyticsReq = httpMock.expectOne(`${environment.apiUrl}/analytics/metrics/summary`);
      analyticsReq.flush({
        success: true,
        data: { metricNames: ['Glucose', 'Cholesterol', 'HDL', 'LDL', 'Triglycerides'] }
      });
    });

    it('should return zeros on API error', (done) => {
      service.getDashboardStats().subscribe((stats: DashboardStats) => {
        expect(stats.totalDocuments).toBe(0);
        expect(stats.documentsThisMonth).toBe(0);
        expect(stats.trackedMetricsCount).toBe(0);
        done();
      });

      const docReq = httpMock.expectOne(`${environment.apiUrl}/documents/stats`);
      docReq.error(new ErrorEvent('Network error'));

      const analyticsReq = httpMock.expectOne(`${environment.apiUrl}/analytics/metrics/summary`);
      analyticsReq.error(new ErrorEvent('Network error'));
    });
  });

  describe('getRecentDocuments', () => {
    it('should return recent documents', (done) => {
      const mockDocuments: RecentDocument[] = [
        { id: '1', filename: 'test.pdf', status: 'COMPLETED', createdAt: '2024-01-01' },
        { id: '2', filename: 'test2.pdf', status: 'PROCESSING', createdAt: '2024-01-02' }
      ];

      service.getRecentDocuments(5).subscribe((documents) => {
        expect(documents.length).toBe(2);
        expect(documents[0].filename).toBe('test.pdf');
        done();
      });

      const req = httpMock.expectOne(
        (request) => request.url === `${environment.apiUrl}/documents` && 
                     request.params.get('size') === '5'
      );
      req.flush({
        success: true,
        data: { content: mockDocuments, totalElements: 2, totalPages: 1, size: 5, number: 0 }
      });
    });

    it('should return empty array on error', (done) => {
      service.getRecentDocuments(5).subscribe((documents) => {
        expect(documents).toEqual([]);
        done();
      });

      const req = httpMock.expectOne(
        (request) => request.url === `${environment.apiUrl}/documents`
      );
      req.error(new ErrorEvent('Network error'));
    });
  });

  describe('getProfileCompletionStatus', () => {
    it('should return true when profile is complete', (done) => {
      service.getProfileCompletionStatus().subscribe((complete) => {
        expect(complete).toBe(true);
        done();
      });

      const req = httpMock.expectOne(`${environment.apiUrl}/users/profile`);
      req.flush({
        success: true,
        data: { dateOfBirth: '1990-01-01', sex: 'male' }
      });
    });

    it('should return false when profile is incomplete', (done) => {
      service.getProfileCompletionStatus().subscribe((complete) => {
        expect(complete).toBe(false);
        done();
      });

      const req = httpMock.expectOne(`${environment.apiUrl}/users/profile`);
      req.flush({
        success: true,
        data: { dateOfBirth: null, sex: null }
      });
    });

    it('should return false on error', (done) => {
      service.getProfileCompletionStatus().subscribe((complete) => {
        expect(complete).toBe(false);
        done();
      });

      const req = httpMock.expectOne(`${environment.apiUrl}/users/profile`);
      req.error(new ErrorEvent('Network error'));
    });
  });
});
