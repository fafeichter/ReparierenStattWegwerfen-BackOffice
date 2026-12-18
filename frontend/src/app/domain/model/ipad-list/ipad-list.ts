import { Component, computed, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ClrDatagridModule, ClrDatagridSortOrder } from '@clr/angular';
import { ModelControllerService, ModelResponse } from '@api/model';
import { RouterLink } from '@angular/router';
import { ReleaseDateComparator } from '../models-list/release-date-comparator';
import { NameFilter } from '../models-list/name-filter';
import { ReleaseDateFilter } from '../models-list/release-date-filter';

@Component({
  imports: [ClrDatagridModule, RouterLink, DatePipe],
  providers: [DatePipe],
  selector: 'app-ipad-list',
  styleUrl: './ipad-list.css',
  templateUrl: './ipad-list.html',
})
export class IPadList {
  public releaseDateComparator = new ReleaseDateComparator();
  public nameFilter = new NameFilter();
  public releaseDateFilter = new ReleaseDateFilter();
  protected readonly ClrDatagridSortOrder = ClrDatagridSortOrder;

  private readonly ipadsResource = inject(ModelControllerService).getAllIPadsResource();
  readonly ipads = computed<ModelResponse[]>(() =>
    this.ipadsResource.hasValue() ? this.ipadsResource.value() : [],
  );
  createDate(year: number, monthIndex: number): Date {
    return new Date(year, monthIndex);
  }
}
