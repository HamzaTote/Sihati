import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideZonelessChangeDetection } from '@angular/core';
import { LoadingSpinnerComponent } from './loading-spinner.component';

describe('LoadingSpinnerComponent', () => {
  let component: LoadingSpinnerComponent;
  let fixture: ComponentFixture<LoadingSpinnerComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoadingSpinnerComponent],
      providers: [provideZonelessChangeDetection()]
    }).compileComponents();

    fixture = TestBed.createComponent(LoadingSpinnerComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render inline spinner by default', () => {
    const inlineSpinner = fixture.nativeElement.querySelector('.spinner-inline');
    expect(inlineSpinner).toBeTruthy();
  });

  it('should render overlay spinner when overlay is true', async () => {
    fixture.componentRef.setInput('overlay', true);
    await fixture.whenStable();
    fixture.detectChanges();
    const overlaySpinner = fixture.nativeElement.querySelector('.spinner-overlay');
    expect(overlaySpinner).toBeTruthy();
  });

  it('should display default message', () => {
    const message = fixture.nativeElement.querySelector('.spinner-message');
    expect(message.textContent).toContain('Loading...');
  });

  it('should display custom message', async () => {
    fixture.componentRef.setInput('message', 'Please wait...');
    fixture.detectChanges();
    await fixture.whenStable();
    const message = fixture.nativeElement.querySelector('.spinner-message');
    expect(message.textContent).toContain('Please wait...');
  });

  it('should have default diameter of 50', () => {
    expect(component.diameter).toBe(50);
  });

  it('should accept custom diameter', async () => {
    fixture.componentRef.setInput('diameter', 100);
    fixture.detectChanges();
    await fixture.whenStable();
    expect(component.diameter).toBe(100);
  });

  it('should render mat-spinner', () => {
    const spinner = fixture.nativeElement.querySelector('mat-spinner');
    expect(spinner).toBeTruthy();
  });
});
