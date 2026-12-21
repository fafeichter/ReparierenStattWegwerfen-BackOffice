import { DeviceOrderedResponse } from '@api/device';
import { DeviceOrderedComparator } from './device-ordered-comparator';

describe('DeviceOrderedComparator', () => {
  function device(deviceId?: number, statusDate?: string): DeviceOrderedResponse {
    return { deviceId, statusDate } as DeviceOrderedResponse;
  }

  it('orders by status date ascending', () => {
    const devices = [
      device(1, '2026-12-03T10:00:00'),
      device(2, '2026-12-01T10:00:00'),
      device(3, '2026-12-02T10:00:00'),
    ];

    expect(devices.sort(DeviceOrderedComparator.compare).map((entry) => entry.deviceId)).toEqual([
      2, 3, 1,
    ]);
  });

  it('orders by device id ascending when the status dates are equal', () => {
    const devices = [device(9, '2026-12-01T10:00:00'), device(4, '2026-12-01T10:00:00')];

    expect(devices.sort(DeviceOrderedComparator.compare).map((entry) => entry.deviceId)).toEqual([
      4, 9,
    ]);
  });

  it('treats missing values as the smallest ones', () => {
    const devices = [device(5, '2026-12-01T10:00:00'), device(undefined, undefined)];

    expect(devices.sort(DeviceOrderedComparator.compare).map((entry) => entry.deviceId)).toEqual([
      undefined,
      5,
    ]);
  });

  it('returns 0 for identical entries', () => {
    expect(DeviceOrderedComparator.compare(device(1, '2026-12-01'), device(1, '2026-12-01'))).toBe(
      0,
    );
  });
});
