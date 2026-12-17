import { DeviceOfferedForSaleResponse } from '@api/device';

export class DeviceOfferedForSaleComparator {
  // order by statusDate asc, deviceId asc
  static compare(
    first: DeviceOfferedForSaleResponse,
    second: DeviceOfferedForSaleResponse,
  ): number {
    return (
      (first.statusDate ?? '').localeCompare(second.statusDate ?? '') ||
      (first.deviceId ?? 0) - (second.deviceId ?? 0)
    );
  }
}
