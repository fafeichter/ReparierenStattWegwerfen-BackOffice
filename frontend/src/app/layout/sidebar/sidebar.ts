import { AfterViewInit, Component, inject, ViewChild } from '@angular/core';
import { ClrIcon, ClrVerticalNav, ClrVerticalNavModule } from '@clr/angular';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { BreakpointObserver, Breakpoints } from '@angular/cdk/layout';
import { toSignal } from '@angular/core/rxjs-interop';
import { map } from 'rxjs';
import { MODEL_ICONS } from '../../domain/model/model-icons';
import { BUSINESS_PARTNER_ICONS } from '../../domain/businesspartner/businesspartner-icons';
import { DEVICE_ICONS } from '../../domain/device/device-icons';

@Component({
  selector: 'app-sidebar',
  imports: [ClrIcon, ClrVerticalNavModule, RouterLink, RouterLinkActive],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.css',
})
export class Sidebar implements AfterViewInit {
  @ViewChild(ClrVerticalNav) verticalNav!: ClrVerticalNav;
  protected readonly MODEL_ICONS = MODEL_ICONS;
  protected readonly BUSINESS_PARTNER_ICONS = BUSINESS_PARTNER_ICONS;
  protected readonly DEVICE_ICONS = DEVICE_ICONS;
  private breakpointObserver = inject(BreakpointObserver);
  readonly isMobile = toSignal(
    this.breakpointObserver.observe([Breakpoints.Handset]).pipe(map((result) => result.matches)),
    { initialValue: true },
  );

  ngAfterViewInit(): void {
    // Wrap in a microtask to prevent ExpressionChangedAfterItHasBeenCheckedError
    queueMicrotask(() => {
      this.verticalNav.collapsed = this.isMobile();
    });
  }
}
