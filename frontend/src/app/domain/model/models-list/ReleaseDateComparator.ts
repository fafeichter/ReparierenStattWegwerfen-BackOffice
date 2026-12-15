import { ClrDatagridComparatorInterface } from '@clr/angular';
import { ModelResponse } from '@api/model';

export class ReleaseDateComparator implements ClrDatagridComparatorInterface<ModelResponse> {
  compare(a: ModelResponse, b: ModelResponse): number {
    return (
      +new Date(a.releaseYear, a.releaseMonth - 1) - +new Date(b.releaseYear, b.releaseMonth - 1)
    );
  }
}
