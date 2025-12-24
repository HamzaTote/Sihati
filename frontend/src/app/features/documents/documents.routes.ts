import { Routes } from '@angular/router';
import { DocumentUploadComponent } from './upload/document-upload.component';
import { DocumentListComponent } from './list/document-list.component';
import { DocumentDetailComponent } from './detail/document-detail.component';

export const DOCUMENTS_ROUTES: Routes = [
  {
    path: '',
    component: DocumentListComponent
  },
  {
    path: 'upload',
    component: DocumentUploadComponent
  },
  {
    path: ':id',
    component: DocumentDetailComponent
  }
];
