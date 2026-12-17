import { Component, inject, input } from '@angular/core';
import { ClrCardModule, ClrIcon } from '@clr/angular';
import { NavItem } from '../../clarity-addons/scrollspy/scrollspy';
import { OidcSecurityService } from 'angular-auth-oidc-client';
import { toSignal } from '@angular/core/rxjs-interop';

@Component({
  imports: [ClrCardModule, ClrIcon],
  selector: 'app-authentication',
  styleUrl: './authentication.css',
  templateUrl: './authentication.html',
})
export class Authentication {
  navItem = input.required<NavItem>();

  private readonly oidcSecurityService = inject(OidcSecurityService);
  readonly authenticated = this.oidcSecurityService.authenticated;
  readonly accessToken = toSignal(this.oidcSecurityService.getAccessToken(), {
    initialValue: null,
  });
  readonly refreshToken = toSignal(this.oidcSecurityService.getRefreshToken(), {
    initialValue: null,
  });
}
