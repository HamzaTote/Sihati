import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { ProfilePromptComponent } from './profile-prompt.component';

describe('ProfilePromptComponent', () => {
  let component: ProfilePromptComponent;
  let fixture: ComponentFixture<ProfilePromptComponent>;

  beforeEach(async () => {
    localStorage.clear();
    
    await TestBed.configureTestingModule({
      imports: [
        ProfilePromptComponent,
        RouterTestingModule,
        NoopAnimationsModule
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ProfilePromptComponent);
    component = fixture.componentInstance;
  });

  afterEach(() => {
    localStorage.clear();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should show prompt when show is true and not dismissed', () => {
    component.show = true;
    component.dismissed = false;
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.profile-prompt')).toBeTruthy();
  });

  it('should hide prompt when show is false', () => {
    component.show = false;
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.profile-prompt')).toBeFalsy();
  });

  it('should hide prompt when dismissed', () => {
    component.show = true;
    component.dismissed = true;
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.profile-prompt')).toBeFalsy();
  });

  it('should dismiss and store in localStorage', () => {
    component.show = true;
    component.dismissed = false;
    fixture.detectChanges();

    spyOn(component.dismissedChange, 'emit');
    component.dismiss();

    expect(component.dismissed).toBe(true);
    expect(localStorage.getItem('sihati_profile_prompt_dismissed')).toBe('true');
    expect(component.dismissedChange.emit).toHaveBeenCalled();
  });

  it('should have link to profile page', () => {
    component.show = true;
    component.dismissed = false;
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('a[routerLink="/profile"]')).toBeTruthy();
  });

  it('should read dismissed state from localStorage on init', () => {
    localStorage.setItem('sihati_profile_prompt_dismissed', 'true');
    
    fixture = TestBed.createComponent(ProfilePromptComponent);
    component = fixture.componentInstance;
    
    expect(component.dismissed).toBe(true);
  });
});
