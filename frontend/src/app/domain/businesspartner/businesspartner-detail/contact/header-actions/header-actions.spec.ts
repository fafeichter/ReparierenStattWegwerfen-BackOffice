import { TestBed } from '@angular/core/testing';
import { BusinessPartnerControllerService } from '@api/businesspartner';
import { of } from 'rxjs';
import { HeaderActions } from './header-actions';

describe('HeaderActions', () => {
  const markBusinessPartnerAsScammer = vi.fn();
  const unmarkBusinessPartnerAsScammer = vi.fn();

  function create(isScammer: boolean) {
    markBusinessPartnerAsScammer.mockReset().mockReturnValue(of(undefined));
    unmarkBusinessPartnerAsScammer.mockReset().mockReturnValue(of(undefined));
    TestBed.configureTestingModule({
      providers: [
        {
          provide: BusinessPartnerControllerService,
          useValue: { markBusinessPartnerAsScammer, unmarkBusinessPartnerAsScammer },
        },
      ],
    });
    const fixture = TestBed.createComponent(HeaderActions);
    fixture.componentRef.setInput('deviceId', 4);
    fixture.componentRef.setInput('isScammer', isScammer);
    fixture.detectChanges();

    return fixture.componentInstance;
  }

  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it('marks the business partner as scammer after confirmation and leaves the flag to the websocket', () => {
    vi.stubGlobal(
      'confirm',
      vi.fn(() => true),
    );
    const component = create(false);

    component.markAsScammer();

    expect(markBusinessPartnerAsScammer).toHaveBeenCalledWith(4);
    expect(component.isScammer()).toBe(false);
  });

  it('does not mark the business partner without confirmation', () => {
    vi.stubGlobal(
      'confirm',
      vi.fn(() => false),
    );
    const component = create(false);

    component.markAsScammer();

    expect(markBusinessPartnerAsScammer).not.toHaveBeenCalled();
    expect(component.isScammer()).toBe(false);
  });

  it('unmarks the scammer after confirmation and leaves the flag to the websocket', () => {
    vi.stubGlobal(
      'confirm',
      vi.fn(() => true),
    );
    const component = create(true);

    component.unmarkAsScammer();

    expect(unmarkBusinessPartnerAsScammer).toHaveBeenCalledWith(4);
    expect(component.isScammer()).toBe(true);
  });

  it('keeps the scammer flag without confirmation', () => {
    vi.stubGlobal(
      'confirm',
      vi.fn(() => false),
    );
    const component = create(true);

    component.unmarkAsScammer();

    expect(unmarkBusinessPartnerAsScammer).not.toHaveBeenCalled();
    expect(component.isScammer()).toBe(true);
  });
});
