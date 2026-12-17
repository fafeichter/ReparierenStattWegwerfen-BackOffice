import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ClrFileInputModule, ClrVerticalNavModule } from '@clr/angular';
import { ReactiveFormsModule } from '@angular/forms';
import { Activity } from './activity/activity';
import { Contact } from './contact/contact';
import { Devices } from './devices/devices';
import { NavItem, Scrollspy } from '../../../clarity-addons/scrollspy/scrollspy';
import { PageSidebar } from '../../../clarity-addons/page-sidebar/page-sidebar';
import { DEVICE_ICONS } from '../../device/device-icons';

@Component({
  selector: 'app-business-partner-detail',
  imports: [
    ClrFileInputModule,
    ReactiveFormsModule,
    Activity,
    Contact,
    Devices,
    Activity,
    ClrVerticalNavModule,
    Scrollspy,
    PageSidebar,
  ],
  templateUrl: './businesspartner-detail.html',
  styleUrl: './businesspartner-detail.css',
})
export class BusinessPartnerDetail {
  navItems: NavItem[] = [
    { id: 'contact', label: 'Contact', icon: 'user' },
    { id: 'devices', label: 'Devices', icon: DEVICE_ICONS.DEVICES },
    { id: 'activity', label: 'Activity', icon: 'timeline' },
  ];
  private route = inject(ActivatedRoute);
  readonly businessPartnerId = signal<number>(
    Number(this.route.snapshot.paramMap.get('businessPartnerId')),
  );
  deviceId = signal(Number(this.route.snapshot.queryParamMap.get('deviceId')) || undefined);
  private router = inject(Router);

  goBack() {
    this.router.navigate(['/devices', this.deviceId()]);
  }
}
