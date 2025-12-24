import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpEvent, HttpEventType, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { 
  ApiResponse, 
  DocumentUploadResponse, 
  DocumentListItem, 
  DocumentDetail, 
  DocumentStatusResponse,
  PageResponse,
  DocumentFilterParams,
  BulkDeleteResponse
} from '../../features/documents/models/document.model';

/**
 * Service for document-related API operations.
 * Handles file uploads with progress tracking.
 */
@Injectable({
  providedIn: 'root'
})
export class DocumentService {
  private http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/documents`;

  /**
   * Upload a document file with progress tracking.
   * @param file The file to upload
   * @returns Observable of HttpEvent for progress tracking
   */
  uploadDocument(file: File): Observable<HttpEvent<ApiResponse<DocumentUploadResponse>>> {
    const formData = new FormData();
    formData.append('file', file);

    return this.http.post<ApiResponse<DocumentUploadResponse>>(
      `${this.apiUrl}/upload`,
      formData,
      {
        reportProgress: true,
        observe: 'events'
      }
    );
  }

  /**
   * Calculate upload progress percentage from HttpEvent.
   * @param event The HttpEvent from upload
   * @returns Progress percentage (0-100) or null if not a progress event
   */
  getUploadProgress(event: HttpEvent<unknown>): number | null {
    if (event.type === HttpEventType.UploadProgress && event.total) {
      return Math.round((100 * event.loaded) / event.total);
    }
    return null;
  }

  /**
   * Check if the event is the final response.
   * @param event The HttpEvent from upload
   * @returns True if this is the response event
   */
  isUploadComplete(event: HttpEvent<unknown>): boolean {
    return event.type === HttpEventType.Response;
  }

  /**
   * Get paginated list of documents for the current user.
   * @param page Page number (0-indexed)
   * @param size Page size
   * @returns Observable of paginated document list
   */
  getDocuments(page: number = 0, size: number = 10): Observable<PageResponse<DocumentListItem>> {
    return this.http.get<ApiResponse<PageResponse<DocumentListItem>>>(
      this.apiUrl,
      { params: { page: page.toString(), size: size.toString() } }
    ).pipe(
      map(response => response.data!)
    );
  }

  /**
   * Get document details by ID.
   * @param id Document ID
   * @returns Observable of document detail
   */
  getDocumentById(id: string): Observable<DocumentDetail> {
    return this.http.get<ApiResponse<DocumentDetail>>(
      `${this.apiUrl}/${id}`
    ).pipe(
      map(response => response.data!)
    );
  }

  /**
   * Get document status for polling.
   * @param id Document ID
   * @returns Observable of document status
   */
  getDocumentStatus(id: string): Observable<DocumentStatusResponse> {
    return this.http.get<ApiResponse<DocumentStatusResponse>>(
      `${this.apiUrl}/${id}/status`
    ).pipe(
      map(response => response.data!)
    );
  }

  /**
   * Get filtered and paginated list of documents.
   * @param filters Filter parameters
   * @returns Observable of paginated document list
   */
  getDocumentsFiltered(filters: DocumentFilterParams): Observable<PageResponse<DocumentListItem>> {
    let params = new HttpParams();
    
    if (filters.status) params = params.set('status', filters.status);
    if (filters.startDate) params = params.set('startDate', filters.startDate);
    if (filters.endDate) params = params.set('endDate', filters.endDate);
    if (filters.search) params = params.set('search', filters.search);
    if (filters.sortBy) params = params.set('sortBy', filters.sortBy);
    if (filters.sortDir) params = params.set('sortDir', filters.sortDir);
    params = params.set('page', (filters.page ?? 0).toString());
    params = params.set('size', (filters.size ?? 10).toString());

    return this.http.get<ApiResponse<PageResponse<DocumentListItem>>>(
      this.apiUrl,
      { params }
    ).pipe(
      map(response => response.data!)
    );
  }

  /**
   * Delete a single document.
   * @param id Document ID
   * @returns Observable of void
   */
  deleteDocument(id: string): Observable<void> {
    return this.http.delete<ApiResponse<void>>(
      `${this.apiUrl}/${id}`
    ).pipe(
      map(() => void 0)
    );
  }

  /**
   * Bulk delete multiple documents.
   * @param ids Array of document IDs
   * @returns Observable of bulk delete response
   */
  bulkDeleteDocuments(ids: string[]): Observable<BulkDeleteResponse> {
    return this.http.delete<ApiResponse<BulkDeleteResponse>>(
      `${this.apiUrl}/bulk`,
      { body: { documentIds: ids } }
    ).pipe(
      map(response => response.data!)
    );
  }
}
