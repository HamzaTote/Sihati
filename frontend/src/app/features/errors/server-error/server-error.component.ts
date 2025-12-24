import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-server-error',
  standalone: true,
  imports: [CommonModule, RouterModule, MatButtonModule, MatIconModule],
  template: `
    <div class="error-container">
      <mat-icon class="error-icon">error_outline</mat-icon>
      <h1>500</h1>
      <h2>Server Error</h2>
      <p>Something went wrong on our end. Please try again later or contact support if the problem persists.</p>
      <div class="actions">
        <button mat-raised-button color="primary" (click)="reload()">
          <mat-icon>refresh</mat-icon>
          Try Again
        </button>
        <button mat-stroked-button routerLink="/dashboard">
          <mat-icon>home</mat-icon>
          Go to Dashboard
        </button>
      </div>
    </div>
  `,
  styles: [`
    .error-container {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      min-height: 60vh;
      text-align: center;
      padding: 24px;

      .error-icon {
        font-size: 120px;
        width: 120px;
        height: 120px;
        color: #f44336;
        margin-bottom: 16px;
      }

      h1 {
        font-size: 72px;
        font-weight: 700;
        margin: 0;
        color: #f44336;
      }

      h2 {
        font-size: 24px;
        font-weight: 500;
        margin: 8px 0 16px;
        color: #333;
      }

      p {
        font-size: 16px;
        color: #666;
        margin: 0 0 32px;
        max-width: 450px;
      }

      .actions {
        display: flex;
        gap: 16px;

        button mat-icon {
          margin-right: 8px;
        }
      }
    }
  `]
})
export class ServerErrorComponent {
  reload(): void {
    window.location.reload();
  }
}
