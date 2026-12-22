import { TestBed } from '@angular/core/testing';
import { SystemInfoControllerService } from '@api/system';
import { fakeResource } from '../../../testing/fake-resource';
import { NAV_ITEM, textOf } from '../../../testing/card';
import { Backend } from './backend';

describe('Backend', () => {
  function render(systemInfo?: object) {
    TestBed.configureTestingModule({
      providers: [
        {
          provide: SystemInfoControllerService,
          useValue: { getSystemInfoResource: () => fakeResource(systemInfo) },
        },
      ],
    });

    const fixture = TestBed.createComponent(Backend);
    fixture.componentRef.setInput('navItem', NAV_ITEM);
    fixture.detectChanges();

    return fixture;
  }

  it('shows the navigation item as card title', () => {
    const fixture = render();

    expect(fixture.nativeElement.querySelector('clr-card').id).toBe('card-id');
    expect(textOf(fixture)).toContain('Card Label');
  });

  it('does not break without system info', () => {
    expect(() => render(undefined)).not.toThrow();
  });

  it('shows the versions of the backend runtime', () => {
    const fixture = render({
      spring: { bootVersion: '4.2.0', frameworkVersion: '7.1.0', activeProfiles: ['prod', 'ai'] },
      java: { runtimeName: 'GraalVM', version: '25', vendor: 'Oracle' },
      os: { name: 'Linux', version: '6.1', arch: 'aarch64' },
    });

    const text = textOf(fixture);
    expect(text).toContain('Spring Boot: 4.2.0');
    expect(text).toContain('Spring Framework: 7.1.0');
    expect(text).toContain('Spring Active Profiles: prod, ai');
    expect(text).toContain('Java: GraalVM 25 (Oracle)');
    expect(text).toContain('OS: Linux 6.1 (aarch64)');
  });
});
