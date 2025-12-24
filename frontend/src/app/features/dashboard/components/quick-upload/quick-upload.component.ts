import { Component, EventEmitter, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressBarModule } from '@angular/material/progress-bar';

@Component({
  selector: 'app-quick-upload',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    MatCardModule,
    MatIconModule,
    MatButtonModule,
    MatProgressBarModule
  ],
  template: `
    <mat-card class="quick-upload">
      <mat-card-content>
        <div 
          class="quick-upload__zone"
          [class.quick-upload__zone--dragover]="isDragOver"
          (dragover)="onDragOver($event)"
          (dragleave)="onDragLeave($event)"
          (drop)="onDrop($event)"
          (click)="fileInput.click()">
          <input 
            #fileInput 
            type="file" 
            hidden 
            accept=".pdf,.jpg,.jpeg,.png"
            (change)="onFileSelected($event)">
          <mat-icon>cloud_upload</mat-icon>
          <p class="quick-upload__title">Quick Upload</p>
          <p class="quick-upload__subtitle">Drag & drop or click to upload</p>
          <p class="quick-upload__hint">PDF, JPG, PNG (max 10MB)</p>
        </div>
        @if (uploading) {
          <mat-progress-bar mode="indeterminate"></mat-progress-bar>
        }
      </mat-card-content>
      <mat-card-actions align="end">
        <a mat-button routerLink="/documents/upload">Go to Upload Page</a>
      </mat-card-actions>
    </mat-card>
  `,
  styles: [`
    .quick-upload {
      height: 100%;
      
      &__zone {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        padding: 32px 16px;
        border: 2px dashed rgba(0, 0, 0, 0.2);
        border-radius: 8px;
        cursor: pointer;
        transition: all 0.2s ease;
        text-align: center;
        
        &:hover {
          border-color: #2196f3;
          background: rgba(33, 150, 243, 0.04);
        }
        
        &--dragover {
          border-color: #2196f3;
          background: rgba(33, 150, 243, 0.08);
        }
        
        mat-icon {
          font-size: 48px;
          width: 48px;
          height: 48px;
          color: #2196f3;
          margin-bottom: 8px;
        }
      }
      
      &__title {
        font-size: 16px;
        font-weight: 500;
        margin: 0 0 4px;
      }
      
      &__subtitle {
        font-size: 14px;
        color: rgba(0, 0, 0, 0.6);
        margin: 0 0 8px;
      }
      
      &__hint {
        font-size: 12px;
        color: rgba(0, 0, 0, 0.4);
        margin: 0;
      }
    }
  `]
})
export class QuickUploadComponent {
  @Output() fileSelected = new EventEmitter<File>();
  
  isDragOver = false;
  uploading = false;

  onDragOver(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
    this.isDragOver = true;
  }

  onDragLeave(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
    this.isDragOver = false;
  }

  onDrop(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
    this.isDragOver = false;
    
    const files = event.dataTransfer?.files;
    if (files && files.length > 0) {
      this.handleFile(files[0]);
    }
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.handleFile(input.files[0]);
    }
  }

  private handleFile(file: File): void {
    const maxSize = 10 * 1024 * 1024; // 10MB
    const allowedTypes = ['application/pdf', 'image/jpeg', 'image/png'];
    
    if (!allowedTypes.includes(file.type)) {
      return;
    }
    
    if (file.size > maxSize) {
      return;
    }
    
    this.fileSelected.emit(file);
  }
}
