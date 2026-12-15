import { ClrDatagridStringFilterInterface } from '@clr/angular';
import { ModelResponse } from '@api/model';

export class NameFilter implements ClrDatagridStringFilterInterface<ModelResponse> {
  accepts(item: ModelResponse, search: string): boolean {
    return item.name.toLowerCase().includes(search.toLowerCase());
  }
}
