import { Component, input } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, Routes } from '@angular/router';
import { PageTitle } from './title';

@Component({ template: '' })
class Blank {}

@Component({ template: '<p class="custom-title">Custom header</p>' })
class CustomHeader {
  readonly route = input<unknown>();
}

const ROUTES: Routes = [
  { path: 'devices', component: Blank, data: { title: 'Devices' } },
  {
    path: 'devices/:id',
    component: Blank,
    data: { title: 'Device', titleComponent: CustomHeader },
  },
  { path: 'untitled', component: Blank },
];

describe('PageTitle', () => {
  async function navigate(url: string) {
    TestBed.configureTestingModule({ providers: [provideRouter(ROUTES)] });
    const router = TestBed.inject(Router);
    const fixture = TestBed.createComponent(PageTitle);
    fixture.detectChanges();

    await router.navigateByUrl(url);
    fixture.detectChanges();

    return fixture;
  }

  it('starts with an empty text title', () => {
    TestBed.configureTestingModule({ providers: [provideRouter(ROUTES)] });

    const fixture = TestBed.createComponent(PageTitle);
    fixture.detectChanges();

    expect(fixture.componentInstance.header()).toEqual({ kind: 'text', text: '' });
  });

  it('shows the text title of the route', async () => {
    const fixture = await navigate('/devices');

    expect(fixture.componentInstance.header()).toEqual({ kind: 'text', text: 'Devices' });
    expect(fixture.nativeElement.querySelector('h1').textContent.trim()).toBe('Devices');
  });

  it('shows the title component instead of the text when the route has one', async () => {
    const fixture = await navigate('/devices/5');

    const header = fixture.componentInstance.header();
    expect(header.kind).toBe('component');
    expect(fixture.nativeElement.querySelector('.custom-title').textContent).toBe('Custom header');
    expect(fixture.nativeElement.querySelector('h1')).toBeNull();
  });

  it('shows an empty title for routes without a title', async () => {
    const fixture = await navigate('/untitled');

    expect(fixture.componentInstance.header()).toEqual({ kind: 'text', text: '' });
  });
});
