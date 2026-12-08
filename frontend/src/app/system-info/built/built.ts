import { Component, input } from '@angular/core';
import { NavItem } from '../../clarity-addons/scrollspy/scrollspy';
import { ClrCardModule, ClrIcon } from '@clr/angular';
import { DatePipe } from '@angular/common';
import { buildInfo } from '../../../environments/build.info';

@Component({
  imports: [ClrCardModule, ClrIcon, DatePipe],
  selector: 'app-build',
  styleUrl: './built.css',
  templateUrl: './built.html',
})
export class Built {
  navItem = input.required<NavItem>();

  protected readonly buildInfo = buildInfo;
}
