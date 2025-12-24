import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { SettingsService } from '../../services/settings.service';
import { AuthService } from '../../../../core/services/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-delete-account-dialog',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatIconModule,
    MatProgressSpinnerModule
  ],
  template: `
    <h2 mat-dialog-title>
      <mat-icon color="warn">warning</mat-icon>
      Delete Account
    </h2>
    <mat-dialog-content>
      <div class="warning-box">
        <p><strong>This action is permanent and cannot be undone.</strong></p>
        <p>The following data will be permanently deleted:</p>
        <ul>
          <li>Your profile and account information</li>
          <li>All uploaded documents</li>
          <li>All health metrics and analysis data</li>
        </ul>
      </div>

      <form [formGroup]="form" class="delete-form">
        <mat-form-field appearance="outline">
          <mat-label>Enter your password</mat-label>
          <input matInput type="password" formControlName="password">
          @if (form.get('password')?.hasError('required') && form.get('password')?.touched) {
            <mat-error>Password is required</mat-error>
          }
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Type DELETE to confirm</mat-label>
          <input matInput formControlName="confirmation">
          @if (form.get('confirmation')?.hasError('pattern')) {
            <mat-error>Please type DELETE to confirm</mat-error>
          }
        </mat-form-field>

        @if (errorMessage) {
          <p class="error-text">{{ errorMessage }}</p>
        }
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="onCancel()" [disabled]="loading">Cancel</button>
      <button mat-raised-button color="warn" (click)="onDelete()" 
              [disabled]="form.invalid || loading">
        @if (loading) {
          <mat-spinner diameter="20"></mat-spinner>
        } @else {
          Delete My Account
        }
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

    .warning-box {
      background-color: #fff3e0;
      border: 1px solid #ff9800;
      border-radius: 4px;
      padding: 16px;
      margin-bottom: 16px;

      p {
        margin: 0 0 8px;
      }

      ul {
        margin: 0;
        padding-left: 20px;
      }
    }

    .delete-form {
      display: flex;
      flex-direction: column;
      gap: 8px;
      min-width: 350px;
    }

    mat-form-field {
      width: 100%;
    }

    .error-text {
      color: #f44336;
      font-size: 12px;
      margin: 0;
    }
  `]
})
export class DeleteAccountDialogComponent {
  private dialogRef = inject(MatDialogRef<DeleteAccountDialogComponent>);
  private fb = inject(FormBuilder);
  private settingsService = inject(SettingsService);
  private authService = inject(AuthService);
  private router = inject(Router);

  form: FormGroup = this.fb.group({
    password: ['', Validators.required],
    confirmation: ['', [Validators.required, Validators.pattern(/^DELETE$/)]]
  });

  loading = false;
  errorMessage = '';

  onCancel(): void {
    this.dialogRef.close(false);
  }

  onDelete(): void {
    if (this.form.invalid) return;

    this.loading = true;
    this.errorMessage = '';

    const { password } = this.form.value;

    this.settingsService.deleteAccount(password).subscribe({
      next: () => {
        this.loading = false;
        this.authService.logout();
        this.dialogRef.close(true);
        this.router.navigate(['/auth/login']);
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err.error?.message || 'Failed to delete account';
      }
    });
  }
}
