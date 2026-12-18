import { Component, inject, Signal } from '@angular/core';
import { NgComponentOutlet } from '@angular/common';
import { ActivatedRoute, ActivatedRouteSnapshot, NavigationEnd, Router } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { filter, map, Observable, of, startWith, switchMap } from 'rxjs';
import { RouteTitleComponent, RouteTitleService } from '../route-title.service';

/** What the header shows: a plain text title, or the route's own title component. */
type Header =
  | { kind: 'text'; text: string }
  | {
      kind: 'component';
      component: RouteTitleComponent;
      inputs: { route: ActivatedRouteSnapshot };
    };

@Component({
  selector: 'app-page-title',
  imports: [NgComponentOutlet],
  styleUrl: './title.css',
  templateUrl: './title.html',
})
export class PageTitle {
  readonly header: Signal<Header>;

  private readonly router = inject(Router);
  private readonly activatedRoute = inject(ActivatedRoute);
  private readonly routeTitle = inject(RouteTitleService);

  constructor() {
    this.header = toSignal(
      this.router.events.pipe(
        filter((event) => event instanceof NavigationEnd),
        startWith(null),
        switchMap(() => this.buildHeader$()),
      ),
      { initialValue: { kind: 'text', text: '' } as Header },
    );
  }

  private buildHeader$(): Observable<Header> {
    let route = this.activatedRoute.root;
    let header$: Observable<Header> | undefined;

    // deepest route with a title wins; on that route a title component beats the text title
    while (route.firstChild) {
      route = route.firstChild;
      const snapshot = route.snapshot;

      const component = this.routeTitle.resolveComponent(snapshot);
      if (component) {
        // a new object per navigation, so the outlet gets the new snapshot
        header$ = of({ kind: 'component', component, inputs: { route: snapshot } });
        continue;
      }

      const title$ = this.routeTitle.resolve(snapshot);
      if (title$) {
        header$ = title$.pipe(map((text): Header => ({ kind: 'text', text })));
      }
    }

    return header$ ?? of({ kind: 'text', text: '' });
  }
}
