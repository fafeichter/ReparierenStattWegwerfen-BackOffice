import { DeviceOfferedForSaleResponse } from '@api/device';
import { DeviceOfferedForSaleComparator } from './device-offered-for-sale-comparator';

describe('DeviceOfferedForSaleComparator', () => {
  function device(deviceId?: number, statusDate?: string): DeviceOfferedForSaleResponse {
    return { deviceId, statusDate } as DeviceOfferedForSaleResponse;
  }

  it('orders by status date ascending', () => {
    const devices = [device(1, '2026-12-03'), device(2, '2026-12-01'), device(3, '2026-12-02')];

    expect(
      devices.sort(DeviceOfferedForSaleComparator.compare).map((entry) => entry.deviceId),
    ).toEqual([2, 3, 1]);
  });

  it('orders by device id ascending when the status dates are equal', () => {
    const devices = [device(9, '2026-12-01'), device(4, '2026-12-01')];

    expect(
      devices.sort(DeviceOfferedForSaleComparator.compare).map((entry) => entry.deviceId),
    ).toEqual([4, 9]);
  });

  it('treats missing values as the smallest ones', () => {
    const devices = [device(5, '2026-12-01'), device(undefined, undefined)];

    expect(
      devices.sort(DeviceOfferedForSaleComparator.compare).map((entry) => entry.deviceId),
    ).toEqual([undefined, 5]);
  });
});
