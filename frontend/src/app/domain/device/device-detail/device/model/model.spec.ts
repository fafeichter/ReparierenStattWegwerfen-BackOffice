import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { textOf } from '../../../../../../testing/card';
import { Model } from './model';

describe('Model of a device', () => {
  function create(device: unknown) {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    const fixture = TestBed.createComponent(Model);
    fixture.componentRef.setInput('device', device);
    fixture.detectChanges();

    return fixture;
  }

  it('links the model and its technical specs', () => {
    const fixture = create({
      model: { id: 2, name: 'MacBook Pro' },
      modelNumber: 'A2918',
      technicalSpecsUrl: 'https://support.apple.com/specs',
    });

    const links = Array.from(fixture.nativeElement.querySelectorAll('a')) as HTMLAnchorElement[];
    expect(links.map((link) => link.getAttribute('href'))).toEqual([
      '/models/2',
      'https://support.apple.com/specs',
    ]);
    expect(textOf(fixture)).toContain('A2918');
  });

  it('renders without a device', () => {
    expect(create(undefined).nativeElement.querySelectorAll('a')).toHaveLength(2);
  });
});
