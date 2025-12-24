import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideZonelessChangeDetection } from '@angular/core';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { of, throwError } from 'rxjs';
import { HttpEventType, HttpResponse } from '@angular/common/http';
import { DocumentUploadComponent } from './document-upload.component';
import { DocumentService } from '../../../core/services/document.service';
import { NotificationService } from '../../../core/services/notification.service';
import { DocumentStatus } from '../models/document.model';

describe('DocumentUploadComponent', () => {
  let component: DocumentUploadComponent;
  let fixture: ComponentFixture<DocumentUploadComponent>;
  let documentService: jasmine.SpyObj<DocumentService>;
  let notificationService: jasmine.SpyObj<NotificationService>;

  const mockSuccessResponse = {
    success: true,
    message: 'Document uploaded successfully',
    data: {
      id: 'test-uuid',
      filename: 'test.pdf',
      status: DocumentStatus.UPLOADED,
      createdAt: '2025-12-13T00:00:00Z'
    },
    timestamp: '2025-12-13T00:00:00Z'
  };

  beforeEach(async () => {
    const docServiceSpy = jasmine.createSpyObj('DocumentService', ['uploadDocument']);
    const notifServiceSpy = jasmine.createSpyObj('NotificationService', ['success', 'error', 'info']);

    await TestBed.configureTestingModule({
      imports: [
        DocumentUploadComponent,
        NoopAnimationsModule
      ],
      providers: [
        provideZonelessChangeDetection(),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: DocumentService, useValue: docServiceSpy },
        { provide: NotificationService, useValue: notifServiceSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(DocumentUploadComponent);
    component = fixture.componentInstance;
    documentService = TestBed.inject(DocumentService) as jasmine.SpyObj<DocumentService>;
    notificationService = TestBed.inject(NotificationService) as jasmine.SpyObj<NotificationService>;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Initial state', () => {
    it('should start in idle state', () => {
      expect(component.isIdle()).toBeTruthy();
      expect(component.uploadProgress()).toBe(0);
      expect(component.selectedFile()).toBeNull();
    });

    it('should render upload zone with file picker', () => {
      const compiled = fixture.nativeElement;
      expect(compiled.querySelector('.drop-zone')).toBeTruthy();
      expect(compiled.querySelector('input[type="file"]')).toBeTruthy();
    });

    it('should have ARIA labels for accessibility', () => {
      const compiled = fixture.nativeElement;
      const dropZone = compiled.querySelector('.drop-zone');
      expect(dropZone.getAttribute('role')).toBe('button');
      expect(dropZone.getAttribute('aria-label')).toContain('Drop zone');
    });
  });

  describe('File validation', () => {
    it('should accept valid PDF file', () => {
      const file = new File(['test'], 'test.pdf', { type: 'application/pdf' });
      documentService.uploadDocument.and.returnValue(of(
        new HttpResponse({ body: mockSuccessResponse })
      ));

      component.onFileSelected({ target: { files: [file] } } as any);

      expect(component.selectedFile()).toBe(file);
      expect(documentService.uploadDocument).toHaveBeenCalledWith(file);
    });

    it('should accept valid JPEG file', () => {
      const file = new File(['test'], 'test.jpg', { type: 'image/jpeg' });
      documentService.uploadDocument.and.returnValue(of(
        new HttpResponse({ body: mockSuccessResponse })
      ));

      component.onFileSelected({ target: { files: [file] } } as any);

      expect(component.selectedFile()).toBe(file);
    });

    it('should accept valid PNG file', () => {
      const file = new File(['test'], 'test.png', { type: 'image/png' });
      documentService.uploadDocument.and.returnValue(of(
        new HttpResponse({ body: mockSuccessResponse })
      ));

      component.onFileSelected({ target: { files: [file] } } as any);

      expect(component.selectedFile()).toBe(file);
    });

    it('should reject invalid file type', () => {
      const file = new File(['test'], 'test.txt', { type: 'text/plain' });

      component.onFileSelected({ target: { files: [file] } } as any);

      expect(component.isError()).toBeTruthy();
      expect(component.errorMessage()).toContain('Invalid file type');
      expect(notificationService.error).toHaveBeenCalled();
    });

    it('should reject file larger than 10MB', () => {
      const largeContent = new Array(11 * 1024 * 1024).fill('a').join('');
      const file = new File([largeContent], 'large.pdf', { type: 'application/pdf' });

      component.onFileSelected({ target: { files: [file] } } as any);

      expect(component.isError()).toBeTruthy();
      expect(component.errorMessage()).toContain('too large');
      expect(notificationService.error).toHaveBeenCalled();
    });
  });

  describe('Drag and drop', () => {
    it('should set dragging state on dragenter', () => {
      const event = new DragEvent('dragenter');
      spyOn(event, 'preventDefault');
      spyOn(event, 'stopPropagation');

      component.onDragEnter(event);

      expect(component.isDragging()).toBeTruthy();
      expect(event.preventDefault).toHaveBeenCalled();
    });

    it('should reset to idle on dragleave', () => {
      component.uploadState.set('dragging');

      const event = new DragEvent('dragleave');
      spyOn(event, 'preventDefault');

      component.onDragLeave(event);

      expect(component.isIdle()).toBeTruthy();
    });

    it('should handle file drop', () => {
      const file = new File(['test'], 'test.pdf', { type: 'application/pdf' });
      const dataTransfer = new DataTransfer();
      dataTransfer.items.add(file);

      const event = new DragEvent('drop', { dataTransfer });
      spyOn(event, 'preventDefault');

      documentService.uploadDocument.and.returnValue(of(
        new HttpResponse({ body: mockSuccessResponse })
      ));

      component.onDrop(event);

      expect(component.selectedFile()).toBe(file);
    });
  });

  describe('Upload progress', () => {
    it('should show progress bar during upload', () => {
      const file = new File(['test'], 'test.pdf', { type: 'application/pdf' });

      documentService.uploadDocument.and.returnValue(of(
        { type: HttpEventType.UploadProgress, loaded: 50, total: 100 } as any,
        new HttpResponse({ body: mockSuccessResponse })
      ));

      component.onFileSelected({ target: { files: [file] } } as any);

      expect(component.uploadProgress()).toBe(50);
    });
  });

  describe('Success state', () => {
    it('should show success state after upload', () => {
      const file = new File(['test'], 'test.pdf', { type: 'application/pdf' });

      documentService.uploadDocument.and.returnValue(of(
        new HttpResponse({ body: mockSuccessResponse })
      ));

      component.onFileSelected({ target: { files: [file] } } as any);

      expect(component.isSuccess()).toBeTruthy();
      expect(component.uploadResult()?.id).toBe('test-uuid');
      expect(notificationService.success).toHaveBeenCalled();
    });

    it('should reset component when upload another is clicked', () => {
      component.uploadState.set('success');
      component.uploadResult.set(mockSuccessResponse.data);

      component.reset();

      expect(component.isIdle()).toBeTruthy();
      expect(component.uploadResult()).toBeNull();
    });
  });

  describe('Error state', () => {
    it('should show error state on upload failure', () => {
      const file = new File(['test'], 'test.pdf', { type: 'application/pdf' });

      documentService.uploadDocument.and.returnValue(
        throwError(() => ({ status: 500, error: { message: 'Server error' } }))
      );

      component.onFileSelected({ target: { files: [file] } } as any);

      expect(component.isError()).toBeTruthy();
      expect(notificationService.error).toHaveBeenCalled();
    });

    it('should retry upload when retry button is clicked', () => {
      const file = new File(['test'], 'test.pdf', { type: 'application/pdf' });
      component.selectedFile.set(file);
      component.uploadState.set('error');

      documentService.uploadDocument.and.returnValue(of(
        new HttpResponse({ body: mockSuccessResponse })
      ));

      component.retry();

      expect(documentService.uploadDocument).toHaveBeenCalledWith(file);
    });

    it('should show specific error for 413 status', () => {
      const file = new File(['test'], 'test.pdf', { type: 'application/pdf' });

      documentService.uploadDocument.and.returnValue(
        throwError(() => ({ status: 413 }))
      );

      component.onFileSelected({ target: { files: [file] } } as any);

      expect(component.errorMessage()).toContain('too large');
    });

    it('should show specific error for 400 status', () => {
      const file = new File(['test'], 'test.pdf', { type: 'application/pdf' });

      documentService.uploadDocument.and.returnValue(
        throwError(() => ({ status: 400, error: { message: 'Invalid file' } }))
      );

      component.onFileSelected({ target: { files: [file] } } as any);

      expect(component.errorMessage()).toContain('Invalid file');
    });
  });
});
