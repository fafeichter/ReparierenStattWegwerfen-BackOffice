import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, Routes } from '@angular/router';
import { of } from 'rxjs';
import { Breadcrumbs } from './breadcrumbs';

@Component({ template: '' })
class Blank {}

const ROUTES: Routes = [
  {
    path: 'devices',
    component: Blank,
    data: { title: 'Devices' },
    children: [{ path: ':id', component: Blank, data: { title: () => of('Device 5') } }],
  },
  { path: 'untitled', component: Blank },
];

describe('Breadcrumbs', () => {
  async function navigate(url: string): Promise<Breadcrumbs> {
    TestBed.configureTestingModule({ providers: [provideRouter(ROUTES)] });
    const router = TestBed.inject(Router);
    const fixture = TestBed.createComponent(Breadcrumbs);
    fixture.detectChanges();

    await router.navigateByUrl(url);
    fixture.detectChanges();

    return fixture.componentInstance;
  }

  it('is empty before the first navigation', () => {
    TestBed.configureTestingModule({ providers: [provideRouter(ROUTES)] });

    const fixture = TestBed.createComponent(Breadcrumbs);
    fixture.detectChanges();

    expect(fixture.componentInstance.items()).toEqual([]);
  });

  it('shows one crumb per titled route with the accumulated link', async () => {
    const breadcrumbs = await navigate('/devices/5');

    expect(breadcrumbs.items()).toEqual([
      { label: 'Devices', routerLink: '/devices' },
      { label: 'Device 5', routerLink: '/devices/5' },
    ]);
  });

  it('shows only the routes that define a title', async () => {
    const breadcrumbs = await navigate('/devices');

    expect(breadcrumbs.items()).toEqual([{ label: 'Devices', routerLink: '/devices' }]);
  });

  it('is empty for routes without any title', async () => {
    const breadcrumbs = await navigate('/untitled');

    expect(breadcrumbs.items()).toEqual([]);
  });
});
