import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatDialogModule, MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

export interface DeleteConfirmDialogData {
  count: number;
  documents: { filename: string }[];
}

@Component({
  selector: 'app-delete-confirm-dialog',
  standalone: true,
  imports: [
    CommonModule,
    MatDialogModule,
    MatButtonModule,
    MatIconModule
  ],
  template: `
    <h2 mat-dialog-title>
      <mat-icon color="warn">warning</mat-icon>
      Confirm Deletion
    </h2>
    <mat-dialog-content>
      <p>Are you sure you want to delete {{ data.count }} document{{ data.count > 1 ? 's' : '' }}?</p>
      @if (data.count <= 5) {
        <ul class="document-list">
          @for (doc of data.documents; track doc.filename) {
            <li>{{ doc.filename }}</li>
          }
        </ul>
      }
      <p class="warning-text">This action cannot be undone.</p>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="onCancel()">Cancel</button>
      <button mat-raised-button color="warn" (click)="onConfirm()">
        Delete
      </button>
    </mat-dialog-actions>
  `,
  styles: [`
    h2 {
      display: flex;
      align-items: center;
      gap: 8px;
      margin: 0;
    }
    
    .document-list {
      margin: 16px 0;
      padding-left: 20px;
      
      li {
        margin-bottom: 4px;
        color: rgba(0, 0, 0, 0.7);
      }
    }
    
    .warning-text {
      color: #f44336;
      font-weight: 500;
      margin-top: 16px;
    }
    
    mat-dialog-actions {
      padding: 16px 0 0;
    }
  `]
})
export class DeleteConfirmDialogComponent {
  private dialogRef = inject(MatDialogRef<DeleteConfirmDialogComponent>);
  data: DeleteConfirmDialogData = inject(MAT_DIALOG_DATA);

  onCancel(): void {
    this.dialogRef.close(false);
  }

  onConfirm(): void {
    this.dialogRef.close(true);
  }
}
