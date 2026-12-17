import { Component, inject, input } from '@angular/core';
import { ClrCardModule, ClrIcon } from '@clr/angular';
import { NavItem } from '../../clarity-addons/scrollspy/scrollspy';
import { JsonPipe } from '@angular/common';
import { OidcSecurityService } from 'angular-auth-oidc-client';
import { toSignal } from '@angular/core/rxjs-interop';

@Component({
  imports: [ClrCardModule, ClrIcon, JsonPipe],
  selector: 'app-user-info',
  styleUrl: './user-info.css',
  templateUrl: './user-info.html',
})
export class UserInfo {
  navItem = input.required<NavItem>();

  private readonly oidcSecurityService = inject(OidcSecurityService);
  readonly accessTokenPayload = toSignal(this.oidcSecurityService.getPayloadFromAccessToken(), {
    initialValue: null,
  });
}
