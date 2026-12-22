import { TestBed } from '@angular/core/testing';
import { buildInfo } from '../../../environments/build.info';
import { NAV_ITEM, textOf } from '../../../testing/card';
import { Built } from './built';

describe('Built', () => {
  it('shows branch, commit and date of the build', () => {
    const fixture = TestBed.createComponent(Built);
    fixture.componentRef.setInput('navItem', NAV_ITEM);
    fixture.detectChanges();

    const text = textOf(fixture);
    expect(text).toContain('Card Label');
    expect(text).toContain(`Branch: ${buildInfo.branch}`);
    expect(text).toContain(`Commit: ${buildInfo.commit}`);
    expect(text).toMatch(/Build Date: \d{2}\. \w{3} \d{4} \d{2}:\d{2}:\d{2}/);
  });
});
