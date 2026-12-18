import { ClrDatagridStringFilterInterface } from '@clr/angular';
import { ModelResponse } from '@api/model';
import { inject } from '@angular/core';
import { DatePipe } from '@angular/common';

export class ReleaseDateFilter implements ClrDatagridStringFilterInterface<ModelResponse> {
  private datePipe = inject(DatePipe);

  accepts(item: ModelResponse, search: string): boolean {
    return (
      this.datePipe.transform(+new Date(item.releaseYear, item.releaseMonth - 1), 'MMM yyyy') || ''
    )
      .toLowerCase()
      .includes(search.toLowerCase());
  }
}
