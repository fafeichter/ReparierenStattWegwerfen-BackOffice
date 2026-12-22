import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { OidcSecurityService } from 'angular-auth-oidc-client';
import { Observable, of } from 'rxjs';
import { Header } from './header';

describe('Header', () => {
  function create(logoff: Observable<unknown> = of(null)) {
    const oidc = {
      userData$: of({ userData: { given_name: 'Max' } }),
      logoff: vi.fn(() => logoff),
    };
    TestBed.configureTestingModule({
      providers: [provideRouter([]), { provide: OidcSecurityService, useValue: oidc }],
    });

    const fixture = TestBed.createComponent(Header);
    fixture.detectChanges();

    return { fixture, oidc };
  }

  it('shows the first name of the user', () => {
    const { fixture } = create();

    expect(fixture.componentInstance.firstName()).toBe('Max');
    expect(
      fixture.nativeElement.querySelector('button[aria-label="open user profile"]').textContent,
    ).toContain('Max');
  });

  it('logs the user off', () => {
    let subscribed = false;
    const { fixture, oidc } = create(
      new Observable(() => {
        subscribed = true;
      }),
    );

    fixture.componentInstance.logout();

    expect(oidc.logoff).toHaveBeenCalledTimes(1);
    expect(subscribed).toBe(true);
  });
});
