import { DeviceOrderedDto } from '@api/device';

export class DeviceOrderedComparator {
  // order by statusDate asc, deviceId asc
  static compare(first: DeviceOrderedDto, second: DeviceOrderedDto): number {
    return (
      (first.statusDate ?? '').localeCompare(second.statusDate ?? '') ||
      (first.deviceId ?? 0) - (second.deviceId ?? 0)
    );
  }
}
