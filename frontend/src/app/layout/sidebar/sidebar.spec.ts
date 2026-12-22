import { BreakpointObserver } from '@angular/cdk/layout';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { Sidebar } from './sidebar';

describe('Sidebar', () => {
  async function render(matches: boolean) {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        {
          provide: BreakpointObserver,
          useValue: { observe: () => of({ matches, breakpoints: {} }) },
        },
      ],
    });

    const fixture = TestBed.createComponent(Sidebar);
    fixture.detectChanges();
    await fixture.whenStable();

    return fixture;
  }

  it('links to the main areas', async () => {
    const fixture = await render(false);

    const links = Array.from<HTMLAnchorElement>(
      fixture.nativeElement.querySelectorAll('a[clrVerticalNavLink]'),
    ).map((link) => link.textContent.trim());
    expect(links).toEqual(['Dashboard', 'Devices', 'Business Partners', 'Models']);
  });

  it('collapses on handsets', async () => {
    const fixture = await render(true);

    expect(fixture.componentInstance.isMobile()).toBe(true);
    expect(fixture.componentInstance.verticalNav.collapsed).toBe(true);
  });

  it('is expanded on larger screens', async () => {
    const fixture = await render(false);

    expect(fixture.componentInstance.isMobile()).toBe(false);
    expect(fixture.componentInstance.verticalNav.collapsed).toBe(false);
  });
});
