import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { QuickUploadComponent } from './quick-upload.component';

describe('QuickUploadComponent', () => {
  let component: QuickUploadComponent;
  let fixture: ComponentFixture<QuickUploadComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        QuickUploadComponent,
        RouterTestingModule,
        NoopAnimationsModule
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(QuickUploadComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should display upload zone', () => {
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.quick-upload__zone')).toBeTruthy();
  });

  it('should emit file when valid file is selected', () => {
    spyOn(component.fileSelected, 'emit');
    
    const file = new File(['test'], 'test.pdf', { type: 'application/pdf' });
    const event = { target: { files: [file] } } as unknown as Event;
    
    component.onFileSelected(event);
    
    expect(component.fileSelected.emit).toHaveBeenCalledWith(file);
  });

  it('should not emit file when file type is invalid', () => {
    spyOn(component.fileSelected, 'emit');
    
    const file = new File(['test'], 'test.exe', { type: 'application/x-msdownload' });
    const event = { target: { files: [file] } } as unknown as Event;
    
    component.onFileSelected(event);
    
    expect(component.fileSelected.emit).not.toHaveBeenCalled();
  });

  it('should set dragover state on dragover', () => {
    const event = new DragEvent('dragover');
    Object.defineProperty(event, 'preventDefault', { value: jasmine.createSpy() });
    Object.defineProperty(event, 'stopPropagation', { value: jasmine.createSpy() });
    
    component.onDragOver(event);
    
    expect(component.isDragOver).toBe(true);
  });

  it('should clear dragover state on dragleave', () => {
    component.isDragOver = true;
    const event = new DragEvent('dragleave');
    Object.defineProperty(event, 'preventDefault', { value: jasmine.createSpy() });
    Object.defineProperty(event, 'stopPropagation', { value: jasmine.createSpy() });
    
    component.onDragLeave(event);
    
    expect(component.isDragOver).toBe(false);
  });

  it('should have link to upload page', () => {
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('a[routerLink="/documents/upload"]')).toBeTruthy();
  });
});
