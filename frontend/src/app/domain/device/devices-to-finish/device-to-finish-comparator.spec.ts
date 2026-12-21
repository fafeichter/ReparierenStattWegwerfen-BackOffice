import { DeviceToFinishResponse } from '@api/device';
import { DeviceToFinishComparator } from './device-to-finish-comparator';

describe('DeviceToFinishComparator', () => {
  function device(
    deviceId: number,
    sortOrder?: number,
    statusDate?: string,
  ): DeviceToFinishResponse {
    return {
      deviceId,
      statusDate,
      status: sortOrder === undefined ? undefined : { sortOrder },
    } as DeviceToFinishResponse;
  }

  it('orders by the sort order of the status ascending', () => {
    const devices = [
      device(1, 30, '2026-12-01T10:00:00'),
      device(2, 10, '2026-12-03T10:00:00'),
      device(3, 20, '2026-12-02T10:00:00'),
    ];

    expect(devices.sort(DeviceToFinishComparator.compare).map((entry) => entry.deviceId)).toEqual([
      2, 3, 1,
    ]);
  });

  it('orders by status date ascending within the same status', () => {
    const devices = [
      device(1, 10, '2026-12-03T10:00:00'),
      device(2, 10, '2026-12-01T10:00:00'),
      device(3, 10, '2026-12-02T10:00:00'),
    ];

    expect(devices.sort(DeviceToFinishComparator.compare).map((entry) => entry.deviceId)).toEqual([
      2, 3, 1,
    ]);
  });

  it('treats a missing status as sort order 0', () => {
    const devices = [device(1, 5, '2026-12-01'), device(2, undefined, '2026-12-02')];

    expect(devices.sort(DeviceToFinishComparator.compare).map((entry) => entry.deviceId)).toEqual([
      2, 1,
    ]);
  });
});
