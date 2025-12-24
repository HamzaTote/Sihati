import { Injectable } from '@angular/core';

/**
 * Service for managing disclaimer acknowledgments.
 * Uses localStorage to persist acknowledgment state per document.
 */
@Injectable({
  providedIn: 'root'
})
export class DisclaimerService {
  private readonly STORAGE_KEY_PREFIX = 'sihati_disclaimer_ack_';

  /**
   * Check if user has acknowledged disclaimer for a specific document.
   * @param documentId The document ID to check
   * @returns true if disclaimer has been acknowledged
   */
  hasAcknowledgedDisclaimer(documentId: string): boolean {
    const key = this.getStorageKey(documentId);
    return localStorage.getItem(key) === 'true';
  }

  /**
   * Record that user has acknowledged disclaimer for a document.
   * @param documentId The document ID to acknowledge
   */
  acknowledgeDisclaimer(documentId: string): void {
    const key = this.getStorageKey(documentId);
    localStorage.setItem(key, 'true');
  }

  /**
   * Clear acknowledgment for a specific document (for testing).
   * @param documentId The document ID to clear
   */
  clearAcknowledgment(documentId: string): void {
    const key = this.getStorageKey(documentId);
    localStorage.removeItem(key);
  }

  private getStorageKey(documentId: string): string {
    return `${this.STORAGE_KEY_PREFIX}${documentId}`;
  }
}
