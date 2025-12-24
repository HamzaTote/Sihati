import { Routes } from '@angular/router';
import { MetricsSummaryTableComponent } from './components/metrics-summary-table/metrics-summary-table.component';

export const ANALYTICS_ROUTES: Routes = [
  {
    path: '',
    component: MetricsSummaryTableComponent
  }
];
