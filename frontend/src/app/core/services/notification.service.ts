import { Injectable, inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';

/**
 * Service for displaying toast notifications using Angular Material Snackbar.
 */
@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private snackBar = inject(MatSnackBar);

  private readonly defaultDuration = 3000;

  /**
   * Display a success notification.
   * @param message The message to display
   * @param duration Duration in milliseconds (default: 3000)
   */
  success(message: string, duration: number = this.defaultDuration): void {
    this.snackBar.open(message, 'Close', {
      duration,
      panelClass: ['notification-success'],
      horizontalPosition: 'end',
      verticalPosition: 'top'
    });
  }

  /**
   * Display an error notification.
   * @param message The message to display
   * @param duration Duration in milliseconds (default: 5000)
   */
  error(message: string, duration: number = 5000): void {
    this.snackBar.open(message, 'Close', {
      duration,
      panelClass: ['notification-error'],
      horizontalPosition: 'end',
      verticalPosition: 'top'
    });
  }

  /**
   * Display an info notification.
   * @param message The message to display
   * @param duration Duration in milliseconds (default: 3000)
   */
  info(message: string, duration: number = this.defaultDuration): void {
    this.snackBar.open(message, 'Close', {
      duration,
      panelClass: ['notification-info'],
      horizontalPosition: 'end',
      verticalPosition: 'top'
    });
  }
}
