import { Component, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { HttpEventType } from '@angular/common/http';
import { DocumentService } from '../../../core/services/document.service';
import { NotificationService } from '../../../core/services/notification.service';
import { DocumentUploadResponse } from '../models/document.model';

type UploadState = 'idle' | 'dragging' | 'uploading' | 'success' | 'error';

const MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
const ALLOWED_TYPES = ['image/jpeg', 'image/png', 'application/pdf'];
const ALLOWED_EXTENSIONS = ['.jpg', '.jpeg', '.png', '.pdf'];

@Component({
  selector: 'app-document-upload',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule
  ],
  templateUrl: './document-upload.component.html',
  styleUrls: ['./document-upload.component.scss']
})
export class DocumentUploadComponent {
  private documentService = inject(DocumentService);
  private notificationService = inject(NotificationService);

  // Reactive state
  uploadState = signal<UploadState>('idle');
  uploadProgress = signal<number>(0);
  selectedFile = signal<File | null>(null);
  uploadResult = signal<DocumentUploadResponse | null>(null);
  errorMessage = signal<string>('');

  // Computed states for template
  isIdle = computed(() => this.uploadState() === 'idle');
  isDragging = computed(() => this.uploadState() === 'dragging');
  isUploading = computed(() => this.uploadState() === 'uploading');
  isSuccess = computed(() => this.uploadState() === 'success');
  isError = computed(() => this.uploadState() === 'error');

  /**
   * Handle file selection from input
   */
  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.handleFile(input.files[0]);
    }
  }

  /**
   * Handle drag enter event
   */
  onDragEnter(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
    this.uploadState.set('dragging');
  }

  /**
   * Handle drag over event
   */
  onDragOver(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
  }

  /**
   * Handle drag leave event
   */
  onDragLeave(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
    if (this.uploadState() === 'dragging') {
      this.uploadState.set('idle');
    }
  }

  /**
   * Handle file drop event
   */
  onDrop(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
    this.uploadState.set('idle');

    const files = event.dataTransfer?.files;
    if (files && files.length > 0) {
      this.handleFile(files[0]);
    }
  }

  /**
   * Validate and process the selected file
   */
  private handleFile(file: File): void {
    // Validate file type
    if (!this.isValidFileType(file)) {
      this.showError('Invalid file type. Please upload a JPEG, PNG, or PDF file.');
      return;
    }

    // Validate file size
    if (!this.isValidFileSize(file)) {
      this.showError('File is too large. Maximum size is 10MB.');
      return;
    }

    // File is valid, start upload
    this.selectedFile.set(file);
    this.errorMessage.set('');
    this.startUpload(file);
  }

  /**
   * Check if file type is allowed
   */
  private isValidFileType(file: File): boolean {
    const extension = '.' + file.name.split('.').pop()?.toLowerCase();
    return ALLOWED_TYPES.includes(file.type) && ALLOWED_EXTENSIONS.includes(extension);
  }

  /**
   * Check if file size is within limit
   */
  private isValidFileSize(file: File): boolean {
    return file.size <= MAX_FILE_SIZE;
  }

  /**
   * Start the upload process
   */
  private startUpload(file: File): void {
    this.uploadState.set('uploading');
    this.uploadProgress.set(0);

    this.documentService.uploadDocument(file).subscribe({
      next: (event) => {
        if (event.type === HttpEventType.UploadProgress && event.total) {
          const progress = Math.round((100 * event.loaded) / event.total);
          this.uploadProgress.set(progress);
        } else if (event.type === HttpEventType.Response) {
          const response = event.body;
          if (response?.success && response.data) {
            this.uploadResult.set(response.data);
            this.uploadState.set('success');
            this.notificationService.success('Document uploaded successfully!');
          } else {
            this.showError(response?.message || 'Upload failed');
          }
        }
      },
      error: (error) => {
        let message = 'Upload failed. Please try again.';
        if (error.status === 413) {
          message = 'File is too large. Maximum size is 10MB.';
        } else if (error.status === 400) {
          message = error.error?.message || 'Invalid file type.';
        } else if (error.status === 401) {
          message = 'Please log in to upload documents.';
        }
        this.showError(message);
      }
    });
  }

  /**
   * Show error state
   */
  private showError(message: string): void {
    this.errorMessage.set(message);
    this.uploadState.set('error');
    this.notificationService.error(message);
  }

  /**
   * Retry upload with the same file
   */
  retry(): void {
    const file = this.selectedFile();
    if (file) {
      this.startUpload(file);
    }
  }

  /**
   * Reset component to upload another file
   */
  reset(): void {
    this.uploadState.set('idle');
    this.uploadProgress.set(0);
    this.selectedFile.set(null);
    this.uploadResult.set(null);
    this.errorMessage.set('');
  }

  /**
   * Trigger file input click
   */
  triggerFileInput(fileInput: HTMLInputElement): void {
    fileInput.click();
  }
}
