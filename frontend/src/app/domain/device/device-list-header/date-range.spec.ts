import { formatDateRange } from './date-range';

describe('formatDateRange', () => {
  it('shows the earliest and the latest date in any order', () => {
    expect(formatDateRange(['2026-12-30', '2026-12-11', '2026-12-20'], 'en-US')).toBe(
      '11.12.2026 – 30.12.2026',
    );
  });

  it('shows a single date only once', () => {
    expect(formatDateRange(['2026-12-28'], 'en-US')).toBe('28.12.2026');
    expect(formatDateRange(['2026-12-28', '2026-12-28'], 'en-US')).toBe('28.12.2026');
  });

  it('is empty without any date', () => {
    expect(formatDateRange([], 'en-US')).toBe('');
    expect(formatDateRange([undefined], 'en-US')).toBe('');
  });
});
