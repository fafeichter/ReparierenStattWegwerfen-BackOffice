import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { ModelControllerService } from '@api/model';
import { fakeResource } from '../../../../testing/fake-resource';
import { MacBookList } from './macbook-list';

describe('MacBookList', () => {
  function create(models?: object[]) {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        {
          provide: ModelControllerService,
          useValue: { getAllMacBooksResource: () => fakeResource(models) },
        },
      ],
    });

    const fixture = TestBed.createComponent(MacBookList);
    fixture.detectChanges();

    return fixture;
  }

  it('lists the models sorted by release date', () => {
    const fixture = create([
      { id: 1, modelNumber: 'A2918', name: 'MacBook One', releaseYear: 2023, releaseMonth: 11 },
      { id: 2, modelNumber: 'A2681', name: 'MacBook Two', releaseYear: 2022, releaseMonth: 7 },
    ]);

    const links = Array.from<HTMLAnchorElement>(
      fixture.nativeElement.querySelectorAll('clr-dg-row a'),
    );
    expect(links.map((link) => link.getAttribute('href'))).toEqual(['/models/2', '/models/1']);
    expect(fixture.componentInstance.macbooks().length).toBe(2);
  });

  it('has no models before anything was loaded', () => {
    expect(create(undefined).componentInstance.macbooks()).toEqual([]);
  });

  it('creates the release date from year and month index', () => {
    const date = create().componentInstance.createDate(2023, 10);

    expect(date.getFullYear()).toBe(2023);
    expect(date.getMonth()).toBe(10);
  });
});
