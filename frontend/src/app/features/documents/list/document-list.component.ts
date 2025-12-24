import { Component, OnInit, OnDestroy, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatChipsModule } from '@angular/material/chips';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatDialogModule, MatDialog } from '@angular/material/dialog';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatSortModule, Sort } from '@angular/material/sort';
import { SelectionModel } from '@angular/cdk/collections';
import { Subject, interval, takeUntil, switchMap, filter, debounceTime, distinctUntilChanged } from 'rxjs';

import { DocumentService } from '../../../core/services/document.service';
import { DocumentListItem, DocumentStatus, PageResponse, DocumentFilterParams } from '../models/document.model';
import { DeleteConfirmDialogComponent } from '../components/delete-confirm-dialog/delete-confirm-dialog.component';

@Component({
  selector: 'app-document-list',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    FormsModule,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatPaginatorModule,
    MatChipsModule,
    MatCheckboxModule,
    MatInputModule,
    MatFormFieldModule,
    MatSelectModule,
    MatDatepickerModule,
    MatNativeDateModule,
    MatButtonToggleModule,
    MatDialogModule,
    MatSnackBarModule,
    MatTooltipModule,
    MatSortModule
  ],
  templateUrl: './document-list.component.html',
  styleUrls: ['./document-list.component.scss']
})
export class DocumentListComponent implements OnInit, OnDestroy {
  private documentService = inject(DocumentService);
  private cdr = inject(ChangeDetectorRef);
  private dialog = inject(MatDialog);
  private snackBar = inject(MatSnackBar);
  private destroy$ = new Subject<void>();
  private searchSubject = new Subject<string>();

  documents: DocumentListItem[] = [];
  displayedColumns = ['select', 'filename', 'status', 'fileSize', 'createdAt', 'actions'];
  selection = new SelectionModel<DocumentListItem>(true, []);
  
  totalElements = 0;
  pageSize = 10;
  pageIndex = 0;
  
  // Filters
  statusFilter: string = '';
  searchQuery: string = '';
  startDate: Date | null = null;
  endDate: Date | null = null;
  sortBy: string = 'createdAt';
  sortDir: 'asc' | 'desc' = 'desc';
  
  loading = false;
  DocumentStatus = DocumentStatus;
  statusOptions = ['', 'UPLOADED', 'PROCESSING', 'COMPLETED', 'FAILED'];

  ngOnInit(): void {
    this.loadDocuments();
    this.startPolling();
    this.setupSearchDebounce();
  }

  private setupSearchDebounce(): void {
    this.searchSubject.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      takeUntil(this.destroy$)
    ).subscribe(query => {
      this.searchQuery = query;
      this.pageIndex = 0;
      this.loadDocuments();
    });
  }

  onSearchInput(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.searchSubject.next(value);
  }

  onStatusFilterChange(): void {
    this.pageIndex = 0;
    this.loadDocuments();
  }

  onDateRangeChange(): void {
    this.pageIndex = 0;
    this.loadDocuments();
  }

  clearFilters(): void {
    this.statusFilter = '';
    this.searchQuery = '';
    this.startDate = null;
    this.endDate = null;
    this.pageIndex = 0;
    this.loadDocuments();
  }

  onSortChange(sort: Sort): void {
    this.sortBy = sort.active || 'createdAt';
    this.sortDir = (sort.direction || 'desc') as 'asc' | 'desc';
    this.loadDocuments();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadDocuments(): void {
    this.loading = true;
    this.selection.clear();
    
    const filters: DocumentFilterParams = {
      status: this.statusFilter || undefined,
      search: this.searchQuery || undefined,
      startDate: this.startDate ? this.formatDate(this.startDate) : undefined,
      endDate: this.endDate ? this.formatDate(this.endDate) : undefined,
      sortBy: this.sortBy,
      sortDir: this.sortDir,
      page: this.pageIndex,
      size: this.pageSize
    };
    
    this.documentService.getDocumentsFiltered(filters)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (response: PageResponse<DocumentListItem>) => {
          this.documents = response.content || [];
          this.totalElements = response.totalElements || 0;
          this.loading = false;
          this.cdr.markForCheck();
        },
        error: () => {
          this.loading = false;
          this.snackBar.open('Failed to load documents', 'Close', { duration: 3000 });
        }
      });
  }

  private formatDate(date: Date): string {
    return date.toISOString().split('T')[0];
  }

  onPageChange(event: PageEvent): void {
    this.pageIndex = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadDocuments();
  }

  private startPolling(): void {
    interval(5000)
      .pipe(
        takeUntil(this.destroy$),
        filter(() => this.hasProcessingDocuments()),
        switchMap(() => this.documentService.getDocuments(this.pageIndex, this.pageSize))
      )
      .subscribe({
        next: (response: PageResponse<DocumentListItem>) => {
          this.documents = response.content;
          this.totalElements = response.totalElements;
        }
      });
  }

  private hasProcessingDocuments(): boolean {
    return this.documents.some(doc => doc.status === DocumentStatus.PROCESSING);
  }

  getStatusColor(status: DocumentStatus): string {
    switch (status) {
      case DocumentStatus.UPLOADED:
        return 'default';
      case DocumentStatus.PROCESSING:
        return 'accent';
      case DocumentStatus.COMPLETED:
        return 'primary';
      case DocumentStatus.FAILED:
        return 'warn';
      default:
        return 'default';
    }
  }

  getStatusIcon(status: DocumentStatus): string {
    switch (status) {
      case DocumentStatus.UPLOADED:
        return 'cloud_upload';
      case DocumentStatus.PROCESSING:
        return 'sync';
      case DocumentStatus.COMPLETED:
        return 'check_circle';
      case DocumentStatus.FAILED:
        return 'error';
      default:
        return 'help';
    }
  }

  formatFileSize(bytes: number): string {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  }

  formatDisplayDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  // Selection methods
  isAllSelected(): boolean {
    const numSelected = this.selection.selected.length;
    const numRows = this.documents.length;
    return numSelected === numRows;
  }

  toggleAllRows(): void {
    if (this.isAllSelected()) {
      this.selection.clear();
    } else {
      this.selection.select(...this.documents);
    }
  }

  // Delete methods
  deleteDocument(doc: DocumentListItem): void {
    const dialogRef = this.dialog.open(DeleteConfirmDialogComponent, {
      width: '400px',
      data: { count: 1, documents: [doc] }
    });

    dialogRef.afterClosed().subscribe(confirmed => {
      if (confirmed) {
        this.documentService.deleteDocument(doc.id)
          .pipe(takeUntil(this.destroy$))
          .subscribe({
            next: () => {
              this.snackBar.open('Document deleted successfully', 'Close', { duration: 3000 });
              this.loadDocuments();
            },
            error: () => {
              this.snackBar.open('Failed to delete document', 'Close', { duration: 3000 });
            }
          });
      }
    });
  }

  bulkDelete(): void {
    const selected = this.selection.selected;
    if (selected.length === 0) return;

    const dialogRef = this.dialog.open(DeleteConfirmDialogComponent, {
      width: '400px',
      data: { count: selected.length, documents: selected }
    });

    dialogRef.afterClosed().subscribe(confirmed => {
      if (confirmed) {
        const ids = selected.map(doc => doc.id);
        this.documentService.bulkDeleteDocuments(ids)
          .pipe(takeUntil(this.destroy$))
          .subscribe({
            next: (response) => {
              this.snackBar.open(`${response.deletedCount} documents deleted`, 'Close', { duration: 3000 });
              this.selection.clear();
              this.loadDocuments();
            },
            error: () => {
              this.snackBar.open('Failed to delete documents', 'Close', { duration: 3000 });
            }
          });
      }
    });
  }
}
