import { Component, OnInit, OnDestroy, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatChipsModule } from '@angular/material/chips';
import { MatExpansionModule } from '@angular/material/expansion';
import { Subject, interval, takeUntil, switchMap, filter } from 'rxjs';

import { DocumentService } from '../../../core/services/document.service';
import { DisclaimerService } from '../../../core/services/disclaimer.service';
import { DocumentDetail, DocumentStatus } from '../models/document.model';
import { MetricCardComponent } from '../components/metric-card/metric-card.component';
import { DisclaimerBannerComponent } from '../components/disclaimer-banner/disclaimer-banner.component';

@Component({
  selector: 'app-document-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatChipsModule,
    MatExpansionModule,
    MetricCardComponent,
    DisclaimerBannerComponent
  ],
  templateUrl: './document-detail.component.html',
  styleUrls: ['./document-detail.component.scss']
})
export class DocumentDetailComponent implements OnInit, OnDestroy {
  private documentService = inject(DocumentService);
  private disclaimerService = inject(DisclaimerService);
  private route = inject(ActivatedRoute);
  private cdr = inject(ChangeDetectorRef);
  private destroy$ = new Subject<void>();

  document: DocumentDetail | null = null;
  loading = true;
  error: string | null = null;
  disclaimerAcknowledged = false;
  ocrExpanded = false;
  DocumentStatus = DocumentStatus;

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.disclaimerAcknowledged = this.disclaimerService.hasAcknowledgedDisclaimer(id);
      this.loadDocument(id);
      this.startPolling(id);
    }
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private loadDocument(id: string): void {
    this.loading = true;
    this.documentService.getDocumentById(id)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (doc) => {
          this.document = doc;
          this.loading = false;
          this.cdr.detectChanges();
        },
        error: (err) => {
          this.error = 'Failed to load document';
          this.loading = false;
        }
      });
  }

  private startPolling(id: string): void {
    interval(5000)
      .pipe(
        takeUntil(this.destroy$),
        filter(() => this.document?.status === DocumentStatus.PROCESSING || 
                     this.document?.status === DocumentStatus.COMPLETED),
        switchMap(() => this.documentService.getDocumentById(id))
      )
      .subscribe({
        next: (doc) => {
          this.document = doc;
          this.cdr.detectChanges();
        }
      });
  }

  onDisclaimerAcknowledged(): void {
    if (this.document) {
      this.disclaimerService.acknowledgeDisclaimer(this.document.id);
      this.disclaimerAcknowledged = true;
    }
  }

  get requiresAcknowledgment(): boolean {
    return !this.disclaimerAcknowledged && this.document?.analysis !== null;
  }

  get canShowAnalysisContent(): boolean {
    return this.disclaimerAcknowledged || !this.document?.analysis;
  }

  getStatusColor(status: DocumentStatus): string {
    switch (status) {
      case DocumentStatus.UPLOADED:
        return 'default';
      case DocumentStatus.PROCESSING:
        return 'accent';
      case DocumentStatus.COMPLETED:
        return 'primary';
      case DocumentStatus.ANALYZED:
        return 'primary';
      case DocumentStatus.FAILED:
      case DocumentStatus.ANALYSIS_FAILED:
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
      case DocumentStatus.ANALYZED:
        return 'insights';
      case DocumentStatus.FAILED:
      case DocumentStatus.ANALYSIS_FAILED:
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

  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }
}
