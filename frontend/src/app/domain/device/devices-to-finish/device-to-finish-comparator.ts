import { DeviceToFinishResponse } from '@api/device';

export class DeviceToFinishComparator {
  // order by status.sortOrder asc, statusDate asc
  static compare(first: DeviceToFinishResponse, second: DeviceToFinishResponse): number {
    return (
      (first.status?.sortOrder ?? 0) - (second.status?.sortOrder ?? 0) ||
      (first.statusDate ?? '').localeCompare(second.statusDate ?? '')
    );
  }
}
