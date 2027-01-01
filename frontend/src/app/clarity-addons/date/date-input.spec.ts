import { FormControl } from '@angular/forms';
import { notInFuture, toIsoDate } from './date-input';

describe('toIsoDate', () => {
  it('converts a date in the format of the app', () => {
    expect(toIsoDate('5.3.2026')).toBe('2026-03-05');
    expect(toIsoDate('24/12/2026')).toBe('2026-12-24');
  });

  it('keeps the date of a native date field', () => {
    expect(toIsoDate('2026-12-15')).toBe('2026-12-15');
  });
});

describe('notInFuture', () => {
  beforeEach(() => {
    vi.useFakeTimers({ toFake: ['Date'] });
    vi.setSystemTime(new Date(2027, 0, 1, 12));
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it('accepts today and the past', () => {
    for (const date of ['01.01.2027', '2027-01-01', '31.12.2026', '2026-12-31']) {
      expect(notInFuture(new FormControl(date))).toBeNull();
    }
  });

  it('rejects the future', () => {
    for (const date of ['02.01.2027', '2027-01-02']) {
      expect(notInFuture(new FormControl(date))).toEqual({ max: true });
    }
  });

  it('ignores empty and incomplete dates', () => {
    for (const date of [null, '', '5', '5.3']) {
      expect(notInFuture(new FormControl(date))).toBeNull();
    }
  });
});
