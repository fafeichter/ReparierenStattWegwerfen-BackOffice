import { convertToParamMap } from '@angular/router';
import { pageFrom, pageSizeFrom } from './page-params';

const PAGE_SIZES = [10, 25, 100];

describe('page params', () => {
  it('reads page and page size', () => {
    const queryParams = convertToParamMap({ page: '3', size: '100' });

    expect(pageFrom(queryParams)).toBe(3);
    expect(pageSizeFrom(queryParams, PAGE_SIZES, 25)).toBe(100);
  });

  it('uses the defaults when nothing is set', () => {
    expect(pageFrom(convertToParamMap({}))).toBe(1);
    expect(pageSizeFrom(convertToParamMap({}), PAGE_SIZES, 25)).toBe(25);
  });

  it.each(['0', '-1', '1.5', 'abc', ''])('ignores the invalid page "%s"', (page) => {
    expect(pageFrom(convertToParamMap({ page }))).toBe(1);
  });

  it.each(['0', '-10', '7', '100000', 'abc', ''])('ignores the invalid size "%s"', (size) => {
    expect(pageSizeFrom(convertToParamMap({ size }), PAGE_SIZES, 25)).toBe(25);
  });
});
