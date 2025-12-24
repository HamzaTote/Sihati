import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideZonelessChangeDetection } from '@angular/core';
import { HttpEventType, HttpResponse } from '@angular/common/http';
import { DocumentService } from './document.service';
import { environment } from '../../../environments/environment';
import { DocumentStatus } from '../../features/documents/models/document.model';

describe('DocumentService', () => {
  let service: DocumentService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideZonelessChangeDetection(),
        provideHttpClient(),
        provideHttpClientTesting(),
        DocumentService
      ]
    });

    service = TestBed.inject(DocumentService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('uploadDocument', () => {
    it('should upload file and receive response', () => {
      const mockFile = new File(['test content'], 'test.pdf', { type: 'application/pdf' });
      const mockResponse = {
        success: true,
        message: 'Document uploaded successfully',
        data: { id: 'test-uuid', filename: 'test.pdf', status: DocumentStatus.UPLOADED, createdAt: '2025-12-13T00:00:00Z' },
        timestamp: '2025-12-13T00:00:00Z'
      };

      let responseReceived = false;
      service.uploadDocument(mockFile).subscribe(event => {
        if (event.type === HttpEventType.Response) {
          responseReceived = true;
          expect(event.body?.success).toBeTrue();
          expect(event.body?.data?.id).toBe('test-uuid');
        }
      });

      const req = httpMock.expectOne(`${environment.apiUrl}/documents/upload`);
      expect(req.request.method).toBe('POST');
      expect(req.request.body instanceof FormData).toBeTruthy();
      req.flush(mockResponse);

      expect(responseReceived).toBeTruthy();
    });
  });

  describe('getUploadProgress', () => {
    it('should calculate progress percentage from upload event', () => {
      const event = { type: HttpEventType.UploadProgress as const, loaded: 50, total: 100 };
      expect(service.getUploadProgress(event)).toBe(50);
    });

    it('should return null for non-progress events', () => {
      const event = { type: HttpEventType.Sent as const };
      expect(service.getUploadProgress(event)).toBeNull();
    });

    it('should return null when total is undefined', () => {
      const event = { type: HttpEventType.UploadProgress as const, loaded: 50 } as any;
      expect(service.getUploadProgress(event)).toBeNull();
    });
  });

  describe('isUploadComplete', () => {
    it('should return true for response events', () => {
      const event = new HttpResponse({ body: {} });
      expect(service.isUploadComplete(event)).toBeTruthy();
    });

    it('should return false for non-response events', () => {
      const event = { type: HttpEventType.UploadProgress as const, loaded: 50, total: 100 };
      expect(service.isUploadComplete(event)).toBeFalsy();
    });
  });
});
