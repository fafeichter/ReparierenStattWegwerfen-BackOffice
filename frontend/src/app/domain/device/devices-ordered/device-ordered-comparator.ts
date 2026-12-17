import { DeviceOrderedResponse } from '@api/device';

export class DeviceOrderedComparator {
  // order by statusDate asc, deviceId asc
  static compare(first: DeviceOrderedResponse, second: DeviceOrderedResponse): number {
    return (
      (first.statusDate ?? '').localeCompare(second.statusDate ?? '') ||
      (first.deviceId ?? 0) - (second.deviceId ?? 0)
    );
  }
}
