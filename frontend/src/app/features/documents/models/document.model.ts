/**
 * Document status enum matching backend DocumentStatus
 */
export enum DocumentStatus {
  UPLOADED = 'UPLOADED',
  PROCESSING = 'PROCESSING',
  COMPLETED = 'COMPLETED',
  FAILED = 'FAILED',
  ANALYZED = 'ANALYZED',
  ANALYSIS_FAILED = 'ANALYSIS_FAILED'
}

/**
 * Metric status enum for health metrics
 */
export enum MetricStatus {
  NORMAL = 'NORMAL',
  BORDERLINE = 'BORDERLINE',
  ABNORMAL = 'ABNORMAL'
}

/**
 * Health metric from AI analysis
 */
export interface HealthMetric {
  name: string;
  value: number;
  unit: string;
  referenceMin: number | null;
  referenceMax: number | null;
  status: MetricStatus;
  explanation?: string;
}

/**
 * Explanation of medical term
 */
export interface Explanation {
  term: string;
  explanation: string;
}

/**
 * AI analysis results
 */
export interface AiAnalysis {
  summary: string;
  explanations: Explanation[];
  metrics: HealthMetric[];
  suggestedQuestions: string[];
  disclaimer: string;
}

/**
 * Response from document upload endpoint
 */
export interface DocumentUploadResponse {
  id: string;
  filename: string;
  status: DocumentStatus;
  createdAt: string;
}

/**
 * Full document representation
 */
export interface Document {
  id: string;
  filename: string;
  storagePath: string;
  contentType: string;
  fileSize: number;
  status: DocumentStatus;
  createdAt: string;
  updatedAt: string;
}

/**
 * Document list item for list view
 */
export interface DocumentListItem {
  id: string;
  filename: string;
  contentType: string;
  fileSize: number;
  status: DocumentStatus;
  createdAt: string;
}

/**
 * Document detail with OCR text and AI analysis
 */
export interface DocumentDetail {
  id: string;
  filename: string;
  contentType: string;
  fileSize: number;
  status: DocumentStatus;
  createdAt: string;
  updatedAt: string;
  ocrText: string | null;
  analysis: AiAnalysis | null;
}

/**
 * Document status response for polling
 */
export interface DocumentStatusResponse {
  id: string;
  status: DocumentStatus;
}

/**
 * Paginated response wrapper
 */
export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

/**
 * Generic API response wrapper matching backend ApiResponse<T>
 */
export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data?: T;
  timestamp: string;
}

/**
 * Filter parameters for document list
 */
export interface DocumentFilterParams {
  status?: string;
  startDate?: string;
  endDate?: string;
  search?: string;
  sortBy?: string;
  sortDir?: 'asc' | 'desc';
  page?: number;
  size?: number;
}

/**
 * Response from bulk delete endpoint
 */
export interface BulkDeleteResponse {
  deletedCount: number;
}
