import { DeviceSparePartResponse } from '@api/device';

export class SparePartComparator {
  static compare(first: DeviceSparePartResponse, second: DeviceSparePartResponse): number {
    return (
      Date.parse(first.date) - Date.parse(second.date) ||
      first.deviceSparePartId - second.deviceSparePartId
    );
  }
}
