import { TestBed } from '@angular/core/testing';
import { OidcSecurityService } from 'angular-auth-oidc-client';
import { of } from 'rxjs';
import { NAV_ITEM, textOf } from '../../../testing/card';
import { UserInfo } from './user-info';

describe('UserInfo', () => {
  it('shows the payload of the access token as json', () => {
    TestBed.configureTestingModule({
      providers: [
        {
          provide: OidcSecurityService,
          useValue: { getPayloadFromAccessToken: () => of({ preferred_username: 'max' }) },
        },
      ],
    });

    const fixture = TestBed.createComponent(UserInfo);
    fixture.componentRef.setInput('navItem', NAV_ITEM);
    fixture.detectChanges();

    const text = textOf(fixture);
    expect(text).toContain('Card Label');
    expect(text).toContain('"preferred_username": "max"');
  });
});
