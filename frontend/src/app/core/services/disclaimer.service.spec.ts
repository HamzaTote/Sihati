import { TestBed } from '@angular/core/testing';
import { provideZonelessChangeDetection } from '@angular/core';
import { DisclaimerService } from './disclaimer.service';

describe('DisclaimerService', () => {
  let service: DisclaimerService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideZonelessChangeDetection()]
    });
    service = TestBed.inject(DisclaimerService);
    localStorage.clear();
  });

  afterEach(() => {
    localStorage.clear();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('hasAcknowledgedDisclaimer', () => {
    it('should return false when no acknowledgment exists', () => {
      expect(service.hasAcknowledgedDisclaimer('doc-123')).toBeFalse();
    });

    it('should return true after acknowledgment', () => {
      service.acknowledgeDisclaimer('doc-123');
      expect(service.hasAcknowledgedDisclaimer('doc-123')).toBeTrue();
    });

    it('should return false for different document ID', () => {
      service.acknowledgeDisclaimer('doc-123');
      expect(service.hasAcknowledgedDisclaimer('doc-456')).toBeFalse();
    });
  });

  describe('acknowledgeDisclaimer', () => {
    it('should persist acknowledgment to localStorage', () => {
      service.acknowledgeDisclaimer('doc-123');
      expect(localStorage.getItem('sihati_disclaimer_ack_doc-123')).toBe('true');
    });

    it('should handle multiple document acknowledgments', () => {
      service.acknowledgeDisclaimer('doc-123');
      service.acknowledgeDisclaimer('doc-456');
      expect(service.hasAcknowledgedDisclaimer('doc-123')).toBeTrue();
      expect(service.hasAcknowledgedDisclaimer('doc-456')).toBeTrue();
    });
  });

  describe('clearAcknowledgment', () => {
    it('should remove acknowledgment from localStorage', () => {
      service.acknowledgeDisclaimer('doc-123');
      expect(service.hasAcknowledgedDisclaimer('doc-123')).toBeTrue();
      
      service.clearAcknowledgment('doc-123');
      expect(service.hasAcknowledgedDisclaimer('doc-123')).toBeFalse();
    });
  });
});
