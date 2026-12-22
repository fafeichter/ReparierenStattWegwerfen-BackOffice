import { ComponentFixture } from '@angular/core/testing';
import { NavItem } from '../app/clarity-addons/scrollspy/scrollspy';

export const NAV_ITEM: NavItem = { id: 'card-id', label: 'Card Label', icon: 'host' };

/** Visible text of a rendered component with all whitespace collapsed. */
export function textOf(fixture: ComponentFixture<unknown>): string {
  const text = (fixture.nativeElement as HTMLElement).textContent ?? '';

  return text.replace(/\s+/g, ' ').trim();
}
