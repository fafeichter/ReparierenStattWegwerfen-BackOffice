import { FailedAsyncEventResponse } from '@api/system';
import { FailedAsyncEventComparator } from './failed-async-event-comparator';

describe('FailedAsyncEventComparator', () => {
  function event(id?: string, publicationDate?: string): FailedAsyncEventResponse {
    return { id, publicationDate } as FailedAsyncEventResponse;
  }

  it('orders by publication date descending (newest first)', () => {
    const events = [
      event('a', '2026-12-01T10:00:00'),
      event('b', '2026-12-03T10:00:00'),
      event('c', '2026-12-02T10:00:00'),
    ];

    expect(events.sort(FailedAsyncEventComparator.compare).map((entry) => entry.id)).toEqual([
      'b',
      'c',
      'a',
    ]);
  });

  it('orders by id ascending when the publication dates are equal', () => {
    const events = [event('b', '2026-12-01T10:00:00'), event('a', '2026-12-01T10:00:00')];

    expect(events.sort(FailedAsyncEventComparator.compare).map((entry) => entry.id)).toEqual([
      'a',
      'b',
    ]);
  });

  it('handles missing values', () => {
    const events = [event('a', '2026-12-01T10:00:00'), event(undefined, undefined)];

    expect(events.sort(FailedAsyncEventComparator.compare).map((entry) => entry.id)).toEqual([
      'a',
      undefined,
    ]);
  });
});
