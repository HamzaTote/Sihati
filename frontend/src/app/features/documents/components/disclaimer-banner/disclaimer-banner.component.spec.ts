import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideZonelessChangeDetection } from '@angular/core';
import { DisclaimerBannerComponent } from './disclaimer-banner.component';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';

describe('DisclaimerBannerComponent', () => {
  let component: DisclaimerBannerComponent;
  let fixture: ComponentFixture<DisclaimerBannerComponent>;

  const mockDisclaimer = 'This is not medical advice. Please consult your healthcare provider.';

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DisclaimerBannerComponent, NoopAnimationsModule],
      providers: [provideZonelessChangeDetection()]
    }).compileComponents();

    fixture = TestBed.createComponent(DisclaimerBannerComponent);
    component = fixture.componentInstance;
    component.disclaimer = mockDisclaimer;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should display disclaimer text', () => {
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.disclaimer-content')?.textContent).toContain(mockDisclaimer);
  });

  describe('acknowledgment checkbox', () => {
    it('should show checkbox when requiresAcknowledgment is true', async () => {
      fixture.componentRef.setInput('requiresAcknowledgment', true);
      fixture.detectChanges();
      await fixture.whenStable();
      const compiled = fixture.nativeElement as HTMLElement;
      expect(compiled.querySelector('.acknowledgment-section')).toBeTruthy();
    });

    it('should hide checkbox when requiresAcknowledgment is false', async () => {
      fixture.componentRef.setInput('requiresAcknowledgment', false);
      fixture.detectChanges();
      await fixture.whenStable();
      const compiled = fixture.nativeElement as HTMLElement;
      expect(compiled.querySelector('.acknowledgment-section')).toBeFalsy();
    });

    it('should emit acknowledged event when checkbox is checked', async () => {
      fixture.componentRef.setInput('requiresAcknowledgment', true);
      fixture.detectChanges();
      await fixture.whenStable();
      
      spyOn(component.acknowledged, 'emit');
      component.onAcknowledgmentChange(true);
      
      expect(component.acknowledged.emit).toHaveBeenCalled();
    });

    it('should not emit acknowledged event when checkbox is unchecked', async () => {
      fixture.componentRef.setInput('requiresAcknowledgment', true);
      fixture.detectChanges();
      await fixture.whenStable();
      
      spyOn(component.acknowledged, 'emit');
      component.onAcknowledgmentChange(false);
      
      expect(component.acknowledged.emit).not.toHaveBeenCalled();
    });

    it('should update isAcknowledged state', () => {
      component.onAcknowledgmentChange(true);
      expect(component.isAcknowledged).toBeTrue();
      
      component.onAcknowledgmentChange(false);
      expect(component.isAcknowledged).toBeFalse();
    });
  });
});
