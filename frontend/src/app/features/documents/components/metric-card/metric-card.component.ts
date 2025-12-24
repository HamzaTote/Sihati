import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';

import { HealthMetric, MetricStatus } from '../../models/document.model';

@Component({
  selector: 'app-metric-card',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatIconModule],
  templateUrl: './metric-card.component.html',
  styleUrls: ['./metric-card.component.scss']
})
export class MetricCardComponent {
  @Input({ required: true }) metric!: HealthMetric;

  MetricStatus = MetricStatus;

  getStatusClass(): string {
    switch (this.metric.status) {
      case MetricStatus.NORMAL:
        return 'status-normal';
      case MetricStatus.BORDERLINE:
        return 'status-borderline';
      case MetricStatus.ABNORMAL:
        return 'status-abnormal';
      default:
        return '';
    }
  }

  getStatusIcon(): string {
    switch (this.metric.status) {
      case MetricStatus.NORMAL:
        return 'check_circle';
      case MetricStatus.BORDERLINE:
        return 'warning';
      case MetricStatus.ABNORMAL:
        return 'error';
      default:
        return 'help';
    }
  }

  getReferenceRange(): string {
    if (this.metric.referenceMin !== null && this.metric.referenceMax !== null) {
      return `${this.metric.referenceMin} - ${this.metric.referenceMax} ${this.metric.unit}`;
    } else if (this.metric.referenceMin !== null) {
      return `≥ ${this.metric.referenceMin} ${this.metric.unit}`;
    } else if (this.metric.referenceMax !== null) {
      return `≤ ${this.metric.referenceMax} ${this.metric.unit}`;
    }
    return 'N/A';
  }
}
