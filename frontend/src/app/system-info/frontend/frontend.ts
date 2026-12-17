import { Component, inject, input, LOCALE_ID, VERSION } from '@angular/core';
import { ClrCardModule, ClrIcon } from '@clr/angular';
import { NavItem } from '../../clarity-addons/scrollspy/scrollspy';
import { version as clarityUiVersion } from '@clr/ui/package.json';
import { version as clarityAngularVersion } from '@clr/angular/package.json';
import { environment } from '../../../environments/environment';

@Component({
  imports: [ClrCardModule, ClrIcon],
  selector: 'app-frontend',
  styleUrl: './frontend.css',
  templateUrl: './frontend.html',
})
export class Frontend {
  navItem = input.required<NavItem>();

  readonly currentLocale = inject(LOCALE_ID);
  readonly angularVersion = VERSION.full;
  clarityUiVersion = clarityUiVersion;
  clarityAngularVersion = clarityAngularVersion;
  protected readonly frontendProduction = environment.production;
}
