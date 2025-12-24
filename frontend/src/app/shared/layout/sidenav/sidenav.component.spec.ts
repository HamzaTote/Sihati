import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideZonelessChangeDetection } from '@angular/core';
import { provideRouter } from '@angular/router';
import { SidenavComponent } from './sidenav.component';

describe('SidenavComponent', () => {
  let component: SidenavComponent;
  let fixture: ComponentFixture<SidenavComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SidenavComponent],
      providers: [
        provideZonelessChangeDetection(),
        provideRouter([])
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(SidenavComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have 5 navigation items', () => {
    expect(component.navItems.length).toBe(5);
  });

  it('should include Dashboard navigation item', () => {
    const dashboardItem = component.navItems.find(item => item.label === 'Dashboard');
    expect(dashboardItem).toBeTruthy();
    expect(dashboardItem?.route).toBe('/dashboard');
    expect(dashboardItem?.icon).toBe('dashboard');
  });

  it('should include Upload navigation item', () => {
    const uploadItem = component.navItems.find(item => item.label === 'Upload');
    expect(uploadItem).toBeTruthy();
    expect(uploadItem?.route).toBe('/documents/upload');
  });

  it('should include Documents navigation item', () => {
    const documentsItem = component.navItems.find(item => item.label === 'Documents');
    expect(documentsItem).toBeTruthy();
    expect(documentsItem?.route).toBe('/documents');
  });

  it('should include Profile navigation item', () => {
    const profileItem = component.navItems.find(item => item.label === 'Profile');
    expect(profileItem).toBeTruthy();
    expect(profileItem?.route).toBe('/profile');
  });

  it('should include Settings navigation item', () => {
    const settingsItem = component.navItems.find(item => item.label === 'Settings');
    expect(settingsItem).toBeTruthy();
    expect(settingsItem?.route).toBe('/settings');
  });

  it('should emit navigationClick when nav item is clicked', () => {
    spyOn(component.navigationClick, 'emit');
    component.onNavClick();
    expect(component.navigationClick.emit).toHaveBeenCalled();
  });

  it('should render all navigation items', () => {
    const navItems = fixture.nativeElement.querySelectorAll('a[mat-list-item]');
    expect(navItems.length).toBe(5);
  });
});
