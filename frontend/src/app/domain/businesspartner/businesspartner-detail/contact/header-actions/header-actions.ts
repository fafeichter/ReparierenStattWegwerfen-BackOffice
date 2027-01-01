import { Component, inject, input } from '@angular/core';
import { ClrDropdownModule, ClrIcon } from '@clr/angular';
import { BusinessPartnerControllerService } from '@api/businesspartner';

@Component({
  imports: [ClrDropdownModule, ClrIcon],
  selector: 'app-header-actions',
  styleUrl: './header-actions.css',
  templateUrl: './header-actions.html',
})
export class HeaderActions {
  deviceId = input.required<number>();
  isScammer = input.required<boolean>();

  private deviceApi = inject(BusinessPartnerControllerService);

  markAsScammer() {
    if (confirm('Do you really want to mark this business partner as scammer?')) {
      this.deviceApi.markBusinessPartnerAsScammer(this.deviceId()).subscribe();
    }
  }

  unmarkAsScammer() {
    if (confirm('Do you really want to unmark this business partner as scammer?')) {
      this.deviceApi.unmarkBusinessPartnerAsScammer(this.deviceId()).subscribe();
    }
  }
}
