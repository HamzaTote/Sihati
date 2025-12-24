import { Component, EventEmitter, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';

interface NavItem {
  label: string;
  route: string;
  icon: string;
}

@Component({
  selector: 'app-sidenav',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    MatListModule,
    MatIconModule
  ],
  templateUrl: './sidenav.component.html',
  styleUrl: './sidenav.component.scss'
})
export class SidenavComponent {
  @Output() navigationClick = new EventEmitter<void>();

  navItems: NavItem[] = [
    { label: 'Dashboard', route: '/dashboard', icon: 'dashboard' },
    { label: 'Upload', route: '/documents/upload', icon: 'cloud_upload' },
    { label: 'Documents', route: '/documents', icon: 'folder' },
    { label: 'Analytics', route: '/analytics', icon: 'analytics' },
    { label: 'Profile', route: '/profile', icon: 'person' },
    { label: 'Settings', route: '/settings', icon: 'settings' }
  ];

  onNavClick(): void {
    this.navigationClick.emit();
  }
}
