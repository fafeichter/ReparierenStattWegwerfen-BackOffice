import { FailedAsyncEventResponse } from '@api/system';

export class FailedAsyncEventComparator {
  static compare(first: FailedAsyncEventResponse, second: FailedAsyncEventResponse): number {
    return (
      (second.publicationDate ?? '').localeCompare(first.publicationDate ?? '') ||
      (first.id ?? '').localeCompare(second.id ?? '')
    );
  }
}
