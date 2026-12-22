import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { SystemInfoControllerService } from '@api/system';
import { signal } from '@angular/core';
import { OidcSecurityService } from 'angular-auth-oidc-client';
import { of } from 'rxjs';
import { fakeResource } from '../../testing/fake-resource';
import { StompService } from '../websocket/stomp-service';
import { SystemInfo } from './system-info';

describe('SystemInfo', () => {
  function render() {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        {
          provide: SystemInfoControllerService,
          useValue: { getSystemInfoResource: () => fakeResource(undefined) },
        },
        { provide: StompService, useValue: { connected: () => false } },
        {
          provide: OidcSecurityService,
          useValue: {
            authenticated: signal({ isAuthenticated: true }),
            getAccessToken: () => of('access'),
            getRefreshToken: () => of('refresh'),
            getPayloadFromAccessToken: () => of({}),
          },
        },
      ],
    });

    const fixture = TestBed.createComponent(SystemInfo);
    fixture.detectChanges();

    return fixture;
  }

  it('offers one navigation item per card', () => {
    const items = render().componentInstance.navItems;

    expect(items.map((item) => item.id)).toEqual([
      'build',
      'backend',
      'frontend',
      'database',
      'asyncevents',
      'websocket',
      'aimodels',
      'userinfo',
      'authentication',
    ]);
  });

  it('renders a card for every navigation item', () => {
    const fixture = render();

    const cardIds = Array.from<HTMLElement>(fixture.nativeElement.querySelectorAll('clr-card')).map(
      (card) => card.id,
    );
    expect(cardIds).toEqual(fixture.componentInstance.navItems.map((item) => item.id));
  });
});
