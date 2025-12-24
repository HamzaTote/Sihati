import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-disclaimer-banner',
  standalone: true,
  imports: [CommonModule, MatIconModule, MatCheckboxModule, FormsModule],
  templateUrl: './disclaimer-banner.component.html',
  styleUrls: ['./disclaimer-banner.component.scss']
})
export class DisclaimerBannerComponent {
  @Input({ required: true }) disclaimer!: string;
  @Input() requiresAcknowledgment = false;
  @Output() acknowledged = new EventEmitter<void>();

  isAcknowledged = false;

  onAcknowledgmentChange(checked: boolean): void {
    this.isAcknowledged = checked;
    if (checked) {
      this.acknowledged.emit();
    }
  }
}
