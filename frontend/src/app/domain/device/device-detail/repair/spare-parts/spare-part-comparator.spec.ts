import { DeviceSparePartResponse } from '@api/device';
import { SparePartComparator } from './spare-part-comparator';

describe('SparePartComparator', () => {
  function sparePart(deviceSparePartId: number, date: string): DeviceSparePartResponse {
    return { deviceSparePartId, name: 'Display', priceNetto: 10, date };
  }

  function sortedIds(spareParts: DeviceSparePartResponse[]): number[] {
    return spareParts.sort(SparePartComparator.compare).map((part) => part.deviceSparePartId);
  }

  it('orders by date ascending', () => {
    expect(
      sortedIds([
        sparePart(1, '2026-12-03T10:00:00'),
        sparePart(2, '2026-12-01T10:00:00'),
        sparePart(3, '2026-12-02T10:00:00'),
      ]),
    ).toEqual([2, 3, 1]);
  });

  it('orders by id ascending when the dates are equal', () => {
    expect(
      sortedIds([sparePart(9, '2026-12-01T10:00:00'), sparePart(4, '2026-12-01T10:00:00')]),
    ).toEqual([4, 9]);
  });
});
