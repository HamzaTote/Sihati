import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { RecentDocumentsComponent } from './recent-documents.component';

describe('RecentDocumentsComponent', () => {
  let component: RecentDocumentsComponent;
  let fixture: ComponentFixture<RecentDocumentsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        RecentDocumentsComponent,
        RouterTestingModule,
        NoopAnimationsModule
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(RecentDocumentsComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should display loading spinner when loading', () => {
    component.loading = true;
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('mat-spinner')).toBeTruthy();
  });

  it('should display empty state when no documents', () => {
    component.loading = false;
    component.documents = [];
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.recent-documents__empty')).toBeTruthy();
    expect(compiled.textContent).toContain('No documents uploaded yet');
  });

  it('should display document list', () => {
    component.loading = false;
    component.documents = [
      { id: '1', filename: 'test.pdf', status: 'COMPLETED', createdAt: '2024-01-01' },
      { id: '2', filename: 'test2.pdf', status: 'PROCESSING', createdAt: '2024-01-02' }
    ];
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const items = compiled.querySelectorAll('mat-list-item');
    expect(items.length).toBe(2);
  });

  it('should show correct status badge', () => {
    component.loading = false;
    component.documents = [
      { id: '1', filename: 'test.pdf', status: 'COMPLETED', createdAt: '2024-01-01' }
    ];
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('mat-chip')?.textContent).toContain('COMPLETED');
  });

  it('should show View All link when documents exist', () => {
    component.loading = false;
    component.documents = [
      { id: '1', filename: 'test.pdf', status: 'COMPLETED', createdAt: '2024-01-01' }
    ];
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('a[routerLink="/documents"]')).toBeTruthy();
  });
});
