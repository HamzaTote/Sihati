import { Injectable, inject } from '@angular/core';
import { MatSnackBar, MatSnackBarConfig } from '@angular/material/snack-bar';

export type ToastType = 'success' | 'error' | 'warning' | 'info';

@Injectable({
  providedIn: 'root'
})
export class ToastService {
  private snackBar = inject(MatSnackBar);

  private readonly defaultConfig: MatSnackBarConfig = {
    duration: 4000,
    horizontalPosition: 'end',
    verticalPosition: 'bottom'
  };

  private readonly typeStyles: Record<ToastType, string> = {
    success: 'toast-success',
    error: 'toast-error',
    warning: 'toast-warning',
    info: 'toast-info'
  };

  show(message: string, type: ToastType = 'info', action: string = 'Close'): void {
    this.snackBar.open(message, action, {
      ...this.defaultConfig,
      panelClass: [this.typeStyles[type]]
    });
  }

  success(message: string, action: string = 'Close'): void {
    this.show(message, 'success', action);
  }

  error(message: string, action: string = 'Close'): void {
    this.show(message, 'error', action);
  }

  warning(message: string, action: string = 'Close'): void {
    this.show(message, 'warning', action);
  }

  info(message: string, action: string = 'Close'): void {
    this.show(message, 'info', action);
  }
}
