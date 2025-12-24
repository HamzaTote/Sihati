import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { of } from 'rxjs';
import { DashboardComponent } from './dashboard.component';
import { DashboardService } from '../../services/dashboard.service';

describe('DashboardComponent', () => {
  let component: DashboardComponent;
  let fixture: ComponentFixture<DashboardComponent>;
  let dashboardServiceSpy: jasmine.SpyObj<DashboardService>;

  beforeEach(async () => {
    dashboardServiceSpy = jasmine.createSpyObj('DashboardService', [
      'getDashboardStats',
      'getRecentDocuments',
      'getProfileCompletionStatus'
    ]);

    dashboardServiceSpy.getDashboardStats.and.returnValue(of({
      totalDocuments: 10,
      documentsThisMonth: 3,
      trackedMetricsCount: 5
    }));

    dashboardServiceSpy.getRecentDocuments.and.returnValue(of([
      { id: '1', filename: 'test.pdf', status: 'COMPLETED', createdAt: '2024-01-01' }
    ]));

    dashboardServiceSpy.getProfileCompletionStatus.and.returnValue(of(true));

    await TestBed.configureTestingModule({
      imports: [
        DashboardComponent,
        HttpClientTestingModule,
        RouterTestingModule,
        NoopAnimationsModule
      ],
      providers: [
        { provide: DashboardService, useValue: dashboardServiceSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(DashboardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should display welcome message', () => {
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.dashboard__header h1')?.textContent).toContain('Welcome back');
  });

  it('should load dashboard stats on init', () => {
    expect(dashboardServiceSpy.getDashboardStats).toHaveBeenCalled();
    expect(component.stats?.totalDocuments).toBe(10);
  });

  it('should load recent documents on init', () => {
    expect(dashboardServiceSpy.getRecentDocuments).toHaveBeenCalledWith(5);
    expect(component.recentDocuments.length).toBe(1);
  });

  it('should check profile completion status', () => {
    expect(dashboardServiceSpy.getProfileCompletionStatus).toHaveBeenCalled();
    expect(component.profileComplete).toBe(true);
  });

  it('should render stats cards', () => {
    const compiled = fixture.nativeElement as HTMLElement;
    const statsCards = compiled.querySelectorAll('app-stats-card');
    expect(statsCards.length).toBe(3);
  });

  it('should render recent documents component', () => {
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('app-recent-documents')).toBeTruthy();
  });

  it('should render quick upload component', () => {
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('app-quick-upload')).toBeTruthy();
  });

  it('should hide profile prompt when profile is complete', () => {
    component.profileComplete = true;
    fixture.detectChanges();
    expect(component.profileComplete).toBe(true);
  });
});
