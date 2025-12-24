import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { provideZonelessChangeDetection } from '@angular/core';
import { Router } from '@angular/router';
import { HeaderComponent } from './header.component';
import { AuthService } from '../../../core/services/auth.service';

describe('HeaderComponent', () => {
  let component: HeaderComponent;
  let fixture: ComponentFixture<HeaderComponent>;
  let mockAuthService: jasmine.SpyObj<AuthService>;
  let mockRouter: jasmine.SpyObj<Router>;

  beforeEach(async () => {
    mockAuthService = jasmine.createSpyObj('AuthService', ['getAccessToken', 'logout']);
    mockRouter = jasmine.createSpyObj('Router', ['navigate']);

    // Return a valid JWT token with email
    const mockToken = btoa(JSON.stringify({ alg: 'HS256' })) + '.' + 
                      btoa(JSON.stringify({ email: 'test@example.com' })) + '.signature';
    mockAuthService.getAccessToken.and.returnValue(mockToken);

    await TestBed.configureTestingModule({
      imports: [HeaderComponent],
      providers: [
        provideZonelessChangeDetection(),
        provideNoopAnimations(),
        { provide: AuthService, useValue: mockAuthService },
        { provide: Router, useValue: mockRouter }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(HeaderComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should display app logo', () => {
    const logo = fixture.nativeElement.querySelector('.logo');
    expect(logo.textContent).toContain('Sihati');
  });

  it('should display user email from token', () => {
    expect(component.userEmail).toBe('test@example.com');
  });

  it('should emit menuClick when menu button is clicked', () => {
    spyOn(component.menuClick, 'emit');
    component.onMenuClick();
    expect(component.menuClick.emit).toHaveBeenCalled();
  });

  it('should call logout and navigate to login', () => {
    component.logout();
    expect(mockAuthService.logout).toHaveBeenCalled();
    expect(mockRouter.navigate).toHaveBeenCalledWith(['/auth/login']);
  });

  it('should return "User" when no token is available', () => {
    mockAuthService.getAccessToken.and.returnValue(null);
    expect(component.userEmail).toBe('User');
  });
});
