import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ClrDatagridModule, ClrDatagridSortOrder } from '@clr/angular';
import { ModelControllerService, ModelResponse } from '@api/model';
import { Component, computed, inject } from '@angular/core';
import { ReleaseDateComparator } from '../models-list/release-date-comparator';
import { NameFilter } from '../models-list/name-filter';
import { ReleaseDateFilter } from '../models-list/release-date-filter';

@Component({
  imports: [ClrDatagridModule, RouterLink, DatePipe],
  providers: [DatePipe],
  selector: 'app-macbook-list',
  styleUrl: './macbook-list.css',
  templateUrl: './macbook-list.html',
})
export class MacBookList {
  public releaseDateComparator = new ReleaseDateComparator();
  public nameFilter = new NameFilter();
  public releaseDateFilter = new ReleaseDateFilter();
  protected readonly ClrDatagridSortOrder = ClrDatagridSortOrder;

  private readonly macbooksResource = inject(ModelControllerService).getAllMacBooksResource();
  readonly macbooks = computed<ModelResponse[]>(() =>
    this.macbooksResource.hasValue() ? this.macbooksResource.value() : [],
  );
  createDate(year: number, monthIndex: number): Date {
    return new Date(year, monthIndex);
  }
}
