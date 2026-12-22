import { TestBed } from '@angular/core/testing';
import { SystemInfoControllerService } from '@api/system';
import { fakeResource } from '../../../testing/fake-resource';
import { Footer } from './footer';

describe('Footer', () => {
  function render(value: boolean | undefined) {
    TestBed.configureTestingModule({
      providers: [
        {
          provide: SystemInfoControllerService,
          useValue: { isRunningOnProdDbAndDataResource: () => fakeResource(value) },
        },
      ],
    });

    const fixture = TestBed.createComponent(Footer);
    fixture.detectChanges();

    return fixture;
  }

  it('warns about invalid data on a test system', () => {
    const fixture = render(false);

    expect(fixture.componentInstance.isRunningOnProdDbAndData()).toBe(false);
    expect(fixture.nativeElement.querySelector('.test-data-warning').textContent).toContain(
      'Testsystem',
    );
  });

  it('shows no warning on the production system', () => {
    const fixture = render(true);

    expect(fixture.componentInstance.isRunningOnProdDbAndData()).toBe(true);
    expect(fixture.nativeElement.querySelector('footer')).toBeNull();
  });

  it('warns as long as the system type is unknown', () => {
    const fixture = render(undefined);

    expect(fixture.componentInstance.isRunningOnProdDbAndData()).toBeUndefined();
    expect(fixture.nativeElement.querySelector('.test-data-warning')).not.toBeNull();
  });
});
