import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatDividerModule } from '@angular/material/divider';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { AuthService } from '../../core/services/auth.service';
import { ChangePasswordDialogComponent } from './components/change-password-dialog/change-password-dialog.component';
import { DeleteAccountDialogComponent } from './components/delete-account-dialog/delete-account-dialog.component';

@Component({
  selector: 'app-settings',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatListModule,
    MatDividerModule,
    MatDialogModule,
    MatSnackBarModule
  ],
  template: `
    <div class="settings-container">
      <h1>Settings</h1>
      
      <mat-card>
        <mat-card-header>
          <mat-card-title>Account Information</mat-card-title>
        </mat-card-header>
        <mat-card-content>
          <mat-list>
            <mat-list-item>
              <mat-icon matListItemIcon>email</mat-icon>
              <div matListItemTitle>Email</div>
              <div matListItemLine>{{ userEmail }}</div>
            </mat-list-item>
            <mat-divider></mat-divider>
            <mat-list-item>
              <mat-icon matListItemIcon>person</mat-icon>
              <div matListItemTitle>Name</div>
              <div matListItemLine>{{ userName }}</div>
            </mat-list-item>
          </mat-list>
        </mat-card-content>
      </mat-card>

      <mat-card>
        <mat-card-header>
          <mat-card-title>Security</mat-card-title>
        </mat-card-header>
        <mat-card-content>
          <button mat-stroked-button (click)="openChangePasswordDialog()">
            <mat-icon>lock</mat-icon>
            Change Password
          </button>
        </mat-card-content>
      </mat-card>

      <mat-card class="danger-zone">
        <mat-card-header>
          <mat-card-title>Danger Zone</mat-card-title>
        </mat-card-header>
        <mat-card-content>
          <p>Once you delete your account, there is no going back. Please be certain.</p>
          <button mat-raised-button color="warn" (click)="openDeleteAccountDialog()">
            <mat-icon>delete_forever</mat-icon>
            Delete Account
          </button>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .settings-container {
      padding: 24px;
      max-width: 800px;
      margin: 0 auto;
      display: flex;
      flex-direction: column;
      gap: 24px;

      h1 {
        margin: 0;
        font-size: 28px;
        font-weight: 500;
      }
    }

    mat-card {
      mat-card-content {
        padding-top: 16px;

        p {
          margin: 0 0 16px;
          color: rgba(0, 0, 0, 0.6);
        }

        button {
          mat-icon {
            margin-right: 8px;
          }
        }
      }
    }

    .danger-zone {
      border: 1px solid #f44336;

      mat-card-header {
        mat-card-title {
          color: #f44336;
        }
      }
    }
  `]
})
export class SettingsComponent implements OnInit {
  private authService = inject(AuthService);
  private dialog = inject(MatDialog);
  private snackBar = inject(MatSnackBar);

  userEmail = '';
  userName = '';

  ngOnInit(): void {
    this.loadUserInfo();
  }

  private loadUserInfo(): void {
    const user = this.authService.getCurrentUser();
    if (user) {
      this.userEmail = user.email;
      this.userName = user.name;
    }
  }

  openChangePasswordDialog(): void {
    const dialogRef = this.dialog.open(ChangePasswordDialogComponent, {
      width: '400px'
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.snackBar.open('Password changed successfully', 'Close', { duration: 3000 });
      }
    });
  }

  openDeleteAccountDialog(): void {
    this.dialog.open(DeleteAccountDialogComponent, {
      width: '450px'
    });
  }
}
