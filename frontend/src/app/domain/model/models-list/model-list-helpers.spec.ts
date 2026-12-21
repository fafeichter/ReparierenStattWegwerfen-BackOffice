import { DatePipe } from '@angular/common';
import { TestBed } from '@angular/core/testing';
import { ModelResponse } from '@api/model';
import { NameFilter } from './name-filter';
import { ReleaseDateComparator } from './release-date-comparator';
import { ReleaseDateFilter } from './release-date-filter';

function model(name: string, releaseYear: number, releaseMonth: number): ModelResponse {
  return { name, releaseYear, releaseMonth } as ModelResponse;
}

describe('NameFilter', () => {
  const filter = new NameFilter();

  it('accepts names that contain the search text, ignoring case', () => {
    expect(filter.accepts(model('MacBook Pro 14 (2023)', 2023, 11), 'macbook pro')).toBe(true);
    expect(filter.accepts(model('MacBook Pro 14 (2023)', 2023, 11), '(2023)')).toBe(true);
  });

  it('rejects names that do not contain the search text', () => {
    expect(filter.accepts(model('MacBook Pro 14 (2023)', 2023, 11), 'ipad')).toBe(false);
  });

  it('accepts everything for an empty search text', () => {
    expect(filter.accepts(model('MacBook Air', 2022, 7), '')).toBe(true);
  });
});

describe('ReleaseDateComparator', () => {
  const comparator = new ReleaseDateComparator();

  it('orders by year first', () => {
    expect(comparator.compare(model('a', 2021, 12), model('b', 2022, 1))).toBeLessThan(0);
    expect(comparator.compare(model('a', 2023, 1), model('b', 2022, 12))).toBeGreaterThan(0);
  });

  it('orders by month within the same year', () => {
    expect(comparator.compare(model('a', 2023, 3), model('b', 2023, 11))).toBeLessThan(0);
  });

  it('returns 0 for the same release month', () => {
    expect(comparator.compare(model('a', 2023, 11), model('b', 2023, 11))).toBe(0);
  });

  it('sorts a list chronologically', () => {
    const models = [model('c', 2023, 11), model('a', 2021, 5), model('b', 2022, 9)];

    expect(
      models.sort((first, second) => comparator.compare(first, second)).map((m) => m.name),
    ).toEqual(['a', 'b', 'c']);
  });
});

describe('ReleaseDateFilter', () => {
  let filter: ReleaseDateFilter;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [DatePipe] });
    filter = TestBed.runInInjectionContext(() => new ReleaseDateFilter());
  });

  it('matches the formatted release month, ignoring case', () => {
    expect(filter.accepts(model('a', 2023, 11), 'nov 2023')).toBe(true);
    expect(filter.accepts(model('a', 2023, 11), '2023')).toBe(true);
  });

  it('rejects other months and years', () => {
    expect(filter.accepts(model('a', 2023, 11), 'dec')).toBe(false);
    expect(filter.accepts(model('a', 2023, 11), '2022')).toBe(false);
  });
});
