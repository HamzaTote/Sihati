import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { provideZonelessChangeDetection } from '@angular/core';
import { DocumentDetailComponent } from './document-detail.component';
import { DocumentService } from '../../../core/services/document.service';
import { DisclaimerService } from '../../../core/services/disclaimer.service';
import { ActivatedRoute } from '@angular/router';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { of } from 'rxjs';
import { DocumentDetail, DocumentStatus, MetricStatus, AiAnalysis } from '../models/document.model';

describe('DocumentDetailComponent', () => {
  let component: DocumentDetailComponent;
  let fixture: ComponentFixture<DocumentDetailComponent>;
  let documentServiceSpy: jasmine.SpyObj<DocumentService>;
  let disclaimerServiceSpy: jasmine.SpyObj<DisclaimerService>;

  const mockAnalysis: AiAnalysis = {
    summary: 'Your blood test results are within normal ranges.',
    explanations: [
      { term: 'Hemoglobin', explanation: 'Protein that carries oxygen' }
    ],
    metrics: [
      {
        name: 'Hemoglobin',
        value: 14.5,
        unit: 'g/dL',
        referenceMin: 12.0,
        referenceMax: 17.5,
        status: MetricStatus.NORMAL
      }
    ],
    suggestedQuestions: ['What lifestyle changes can improve my results?'],
    disclaimer: 'This is not medical advice.'
  };

  const mockDocumentWithAnalysis: DocumentDetail = {
    id: 'doc-123',
    filename: 'blood_test.pdf',
    contentType: 'application/pdf',
    fileSize: 1024,
    status: DocumentStatus.ANALYZED,
    createdAt: '2024-01-01T00:00:00Z',
    updatedAt: '2024-01-01T00:00:00Z',
    ocrText: 'Sample OCR text',
    analysis: mockAnalysis
  };

  const mockDocumentProcessing: DocumentDetail = {
    ...mockDocumentWithAnalysis,
    status: DocumentStatus.PROCESSING,
    analysis: null
  };

  const mockDocumentAnalysisFailed: DocumentDetail = {
    ...mockDocumentWithAnalysis,
    status: DocumentStatus.ANALYSIS_FAILED,
    analysis: null
  };

  beforeEach(async () => {
    documentServiceSpy = jasmine.createSpyObj('DocumentService', ['getDocumentById']);
    disclaimerServiceSpy = jasmine.createSpyObj('DisclaimerService', [
      'hasAcknowledgedDisclaimer',
      'acknowledgeDisclaimer'
    ]);

    documentServiceSpy.getDocumentById.and.returnValue(of(mockDocumentWithAnalysis));
    disclaimerServiceSpy.hasAcknowledgedDisclaimer.and.returnValue(false);

    await TestBed.configureTestingModule({
      imports: [DocumentDetailComponent, NoopAnimationsModule],
      providers: [
        provideZonelessChangeDetection(),
        { provide: DocumentService, useValue: documentServiceSpy },
        { provide: DisclaimerService, useValue: disclaimerServiceSpy },
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              paramMap: {
                get: () => 'doc-123'
              }
            }
          }
        }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(DocumentDetailComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    fixture.detectChanges();
    expect(component).toBeTruthy();
  });

  describe('AI Analysis display', () => {
    it('should display AI summary when analysis exists', () => {
      disclaimerServiceSpy.hasAcknowledgedDisclaimer.and.returnValue(true);
      fixture.detectChanges();
      
      const compiled = fixture.nativeElement as HTMLElement;
      expect(compiled.querySelector('.ai-summary-section')).toBeTruthy();
      expect(compiled.querySelector('.summary-text')?.textContent).toContain('within normal ranges');
    });

    it('should display metrics grid when analysis has metrics', () => {
      disclaimerServiceSpy.hasAcknowledgedDisclaimer.and.returnValue(true);
      fixture.detectChanges();
      
      const compiled = fixture.nativeElement as HTMLElement;
      expect(compiled.querySelector('.metrics-section')).toBeTruthy();
      expect(compiled.querySelector('app-metric-card')).toBeTruthy();
    });

    it('should display suggested questions list', () => {
      disclaimerServiceSpy.hasAcknowledgedDisclaimer.and.returnValue(true);
      fixture.detectChanges();
      
      const compiled = fixture.nativeElement as HTMLElement;
      expect(compiled.querySelector('.questions-section')).toBeTruthy();
      expect(compiled.querySelector('.questions-list li')?.textContent).toContain('lifestyle changes');
    });

    it('should show disclaimer banner always visible', () => {
      fixture.detectChanges();
      
      const compiled = fixture.nativeElement as HTMLElement;
      expect(compiled.querySelector('app-disclaimer-banner')).toBeTruthy();
    });
  });

  describe('Disclaimer acknowledgment', () => {
    it('should gate content until disclaimer acknowledged (first-time)', () => {
      disclaimerServiceSpy.hasAcknowledgedDisclaimer.and.returnValue(false);
      fixture.detectChanges();
      
      const compiled = fixture.nativeElement as HTMLElement;
      expect(compiled.querySelector('.acknowledgment-required')).toBeTruthy();
      expect(compiled.querySelector('.metrics-section')).toBeFalsy();
    });

    it('should show content immediately if already acknowledged', () => {
      disclaimerServiceSpy.hasAcknowledgedDisclaimer.and.returnValue(true);
      fixture.detectChanges();
      
      const compiled = fixture.nativeElement as HTMLElement;
      expect(compiled.querySelector('.acknowledgment-required')).toBeFalsy();
      expect(compiled.querySelector('.metrics-section')).toBeTruthy();
    });

    it('should call disclaimerService on acknowledgment', () => {
      fixture.detectChanges();
      component.onDisclaimerAcknowledged();
      
      expect(disclaimerServiceSpy.acknowledgeDisclaimer).toHaveBeenCalledWith('doc-123');
      expect(component.disclaimerAcknowledged).toBeTrue();
    });
  });

  describe('OCR text expandable section', () => {
    it('should show OCR text in expandable section', () => {
      disclaimerServiceSpy.hasAcknowledgedDisclaimer.and.returnValue(true);
      fixture.detectChanges();
      
      const compiled = fixture.nativeElement as HTMLElement;
      expect(compiled.querySelector('.ocr-accordion')).toBeTruthy();
      expect(compiled.querySelector('mat-expansion-panel')).toBeTruthy();
    });
  });

  describe('Status handling', () => {
    it('should handle ANALYZED status correctly', () => {
      fixture.detectChanges();
      
      expect(component.getStatusColor(DocumentStatus.ANALYZED)).toBe('primary');
      expect(component.getStatusIcon(DocumentStatus.ANALYZED)).toBe('insights');
    });

    it('should handle ANALYSIS_FAILED status with error message', () => {
      documentServiceSpy.getDocumentById.and.returnValue(of(mockDocumentAnalysisFailed));
      fixture.detectChanges();
      
      const compiled = fixture.nativeElement as HTMLElement;
      expect(compiled.querySelector('.failed-state')).toBeTruthy();
      expect(compiled.textContent).toContain('AI analysis failed');
    });

    it('should show loading state during PROCESSING', () => {
      documentServiceSpy.getDocumentById.and.returnValue(of(mockDocumentProcessing));
      fixture.detectChanges();
      
      const compiled = fixture.nativeElement as HTMLElement;
      expect(compiled.querySelector('.processing-state')).toBeTruthy();
    });
  });

  describe('requiresAcknowledgment getter', () => {
    it('should return true when not acknowledged and analysis exists', () => {
      disclaimerServiceSpy.hasAcknowledgedDisclaimer.and.returnValue(false);
      fixture.detectChanges();
      
      expect(component.requiresAcknowledgment).toBeTrue();
    });

    it('should return false when already acknowledged', () => {
      disclaimerServiceSpy.hasAcknowledgedDisclaimer.and.returnValue(true);
      fixture.detectChanges();
      
      expect(component.requiresAcknowledgment).toBeFalse();
    });
  });
});
