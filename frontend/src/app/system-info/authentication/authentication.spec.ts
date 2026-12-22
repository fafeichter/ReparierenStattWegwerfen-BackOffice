import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { OidcSecurityService } from 'angular-auth-oidc-client';
import { of } from 'rxjs';
import { NAV_ITEM, textOf } from '../../../testing/card';
import { Authentication } from './authentication';

describe('Authentication', () => {
  function render(authenticated: boolean) {
    TestBed.configureTestingModule({
      providers: [
        {
          provide: OidcSecurityService,
          useValue: {
            authenticated: signal({ isAuthenticated: authenticated, allConfigsAuthenticated: [] }),
            getAccessToken: () => of('access-123'),
            getRefreshToken: () => of('refresh-456'),
          },
        },
      ],
    });

    const fixture = TestBed.createComponent(Authentication);
    fixture.componentRef.setInput('navItem', NAV_ITEM);
    fixture.detectChanges();

    return fixture;
  }

  it('shows the authentication state and both tokens', () => {
    const text = textOf(render(true));

    expect(text).toContain('Card Label');
    expect(text).toContain('Authenticated: true');
    expect(text).toContain('Token: access-123');
    expect(text).toContain('Refresh Token: refresh-456');
  });

  it('shows an unauthenticated user', () => {
    expect(textOf(render(false))).toContain('Authenticated: false');
  });
});
