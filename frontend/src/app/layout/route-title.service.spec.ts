import { inject, Injectable } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot } from '@angular/router';
import { firstValueFrom, Observable, of, Subject, throwError, toArray } from 'rxjs';
import { RouteTitleService, TitleFn } from './route-title.service';

@Injectable({ providedIn: 'root' })
class TitleLookup {
  find(): string {
    return 'Looked up';
  }
}

class SampleTitleComponent {}

function snapshot(data?: Record<string, unknown>): ActivatedRouteSnapshot {
  return { routeConfig: data ? { data } : null } as unknown as ActivatedRouteSnapshot;
}

describe('RouteTitleService', () => {
  let service: RouteTitleService;

  beforeEach(() => {
    service = TestBed.inject(RouteTitleService);
  });

  async function emitted(title$: Observable<string> | undefined): Promise<string[]> {
    return firstValueFrom(title$!.pipe(toArray()));
  }

  describe('resolve', () => {
    it('returns undefined for a route without config', () => {
      expect(service.resolve(snapshot())).toBeUndefined();
    });

    it('returns undefined for a route without title', () => {
      expect(service.resolve(snapshot({ other: 'value' }))).toBeUndefined();
    });

    it('returns a static title as it is', async () => {
      expect(await emitted(service.resolve(snapshot({ title: 'Devices' })))).toEqual(['Devices']);
    });

    it('starts with an empty placeholder and then emits the synchronous result of a function', async () => {
      const title: TitleFn = () => 'Device #7';

      expect(await emitted(service.resolve(snapshot({ title })))).toEqual(['', 'Device #7']);
    });

    it('resolves a promise title', async () => {
      const title: TitleFn = () => Promise.resolve('From promise');

      const titles$ = service.resolve(snapshot({ title }))!;
      const result = firstValueFrom(titles$.pipe(toArray()));

      expect(await result).toEqual(['', 'From promise']);
    });

    it('resolves an observable title and emits every value', async () => {
      const title: TitleFn = () => of('First', 'Second');

      expect(await emitted(service.resolve(snapshot({ title })))).toEqual(['', 'First', 'Second']);
    });

    it('shows the placeholder until the observable emits', () => {
      const source = new Subject<string>();
      const title: TitleFn = () => source;
      const values: string[] = [];

      service.resolve(snapshot({ title }))!.subscribe((value) => values.push(value));
      expect(values).toEqual(['']);

      source.next('Loaded');
      expect(values).toEqual(['', 'Loaded']);
    });

    it('falls back to an empty title when the function fails', async () => {
      const title: TitleFn = () => throwError(() => new Error('backend down'));

      expect(await emitted(service.resolve(snapshot({ title })))).toEqual(['', '']);
    });

    it('falls back to an empty title when the function throws', async () => {
      const title: TitleFn = () => {
        throw new Error('boom');
      };

      expect(await emitted(service.resolve(snapshot({ title })))).toEqual(['', '']);
    });

    it('runs the function in an injection context', async () => {
      const title: TitleFn = () => inject(TitleLookup).find();

      expect(await emitted(service.resolve(snapshot({ title })))).toEqual(['', 'Looked up']);
    });

    it('calls the function once per snapshot and shares the result', () => {
      let calls = 0;
      const title: TitleFn = () => {
        calls++;
        return of('Shared');
      };
      const route = snapshot({ title });

      service.resolve(route)!.subscribe();
      service.resolve(route)!.subscribe();

      expect(calls).toBe(1);
      expect(service.resolve(route)).toBe(service.resolve(route));
    });

    it('stops listening to a live title when nobody uses it anymore', () => {
      const source = new Subject<string>();
      const route = snapshot({ title: () => source });
      const first = service.resolve(route)!.subscribe();
      const second = service.resolve(route)!.subscribe();

      first.unsubscribe();
      expect(source.observed).toBe(true);

      second.unsubscribe();
      expect(source.observed).toBe(false);
    });

    it('calls the function again for a new snapshot (new navigation)', () => {
      let calls = 0;
      const title: TitleFn = () => {
        calls++;
        return of('Shared');
      };

      service.resolve(snapshot({ title }))!.subscribe();
      service.resolve(snapshot({ title }))!.subscribe();

      expect(calls).toBe(2);
    });
  });

  describe('resolveComponent', () => {
    it('returns the title component of the route', () => {
      expect(service.resolveComponent(snapshot({ titleComponent: SampleTitleComponent }))).toBe(
        SampleTitleComponent,
      );
    });

    it('returns undefined when the route defines no title component', () => {
      expect(service.resolveComponent(snapshot({ title: 'Devices' }))).toBeUndefined();
      expect(service.resolveComponent(snapshot())).toBeUndefined();
    });
  });
});
