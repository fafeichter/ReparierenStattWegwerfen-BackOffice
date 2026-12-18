import { Component, inject } from '@angular/core';
import { ClrDropdownModule, ClrIcon, ClrIfOpen, ClrLayoutModule } from '@clr/angular';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { OidcSecurityService } from 'angular-auth-oidc-client';
import { toSignal } from '@angular/core/rxjs-interop';
import { map } from 'rxjs';

@Component({
  selector: 'app-header',
  imports: [ClrDropdownModule, ClrIcon, ClrIfOpen, RouterLink, RouterLinkActive, ClrLayoutModule],
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class Header {
  private readonly oidcSecurityService = inject(OidcSecurityService);
  readonly firstName = toSignal(
    this.oidcSecurityService.userData$.pipe(map(({ userData }) => userData?.given_name)),
  );
  private readonly router = inject(Router);

  logout() {
    this.oidcSecurityService.logoff().subscribe();
  }
}
