import { ParamMap } from '@angular/router';

export function pageFrom(queryParams: ParamMap): number {
  const page = Number(queryParams.get('page'));

  return Number.isInteger(page) && page > 0 ? page : 1;
}

export function pageSizeFrom(
  queryParams: ParamMap,
  pageSizes: number[],
  defaultPageSize: number,
): number {
  const pageSize = Number(queryParams.get('size'));

  return pageSizes.includes(pageSize) ? pageSize : defaultPageSize;
}
