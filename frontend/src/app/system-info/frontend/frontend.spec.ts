import { TestBed } from '@angular/core/testing';
import { VERSION } from '@angular/core';
import { NAV_ITEM, textOf } from '../../../testing/card';
import { Frontend } from './frontend';

describe('Frontend', () => {
  it('shows the versions and the environment of the frontend', () => {
    const fixture = TestBed.createComponent(Frontend);
    fixture.componentRef.setInput('navItem', NAV_ITEM);
    fixture.detectChanges();

    const text = textOf(fixture);
    expect(text).toContain('Card Label');
    expect(text).toContain(`Angular: ${VERSION.full}`);
    expect(text).toContain('Production: false');
    expect(text).toContain('Locale: en-US');
    expect(fixture.componentInstance.clarityUiVersion).toBeTruthy();
    expect(fixture.componentInstance.clarityAngularVersion).toBeTruthy();
  });
});
