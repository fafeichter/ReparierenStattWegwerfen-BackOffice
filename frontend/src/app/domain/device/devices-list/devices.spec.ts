import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { DeviceSearchControllerService } from '@api/device';
import { fakeResource } from '../../../../testing/fake-resource';
import { Devices } from './devices';

function device(deviceId: number, name = 'MacBook Pro') {
  return { deviceId, model: { name }, status: { name: 'In repair' }, earning: 10 };
}

describe('Devices', () => {
  async function create(page?: object, url = '/devices') {
    const searchResource = vi.fn((_params: () => unknown) => fakeResource(page));
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'devices', component: Devices }]),
        { provide: DeviceSearchControllerService, useValue: { searchResource } },
      ],
    });

    const harness = await RouterTestingHarness.create();
    const component = await harness.navigateByUrl(url, Devices);
    await harness.fixture.whenStable();
    const requestParams = () => searchResource.mock.calls[0][0]();
    const currentUrl = () => TestBed.inject(Router).url;

    return { harness, component, requestParams, currentUrl };
  }

  it('starts with the first page without inactive devices and shows it in the url', async () => {
    const { requestParams, currentUrl } = await create();

    expect(requestParams()).toEqual({
      page: { page: 0, size: 25 },
      includeInactiveDevices: false,
    });
    expect(currentUrl()).toBe('/devices?page=1&size=25&inactive=false');
  });

  it('restores page, page size and toggle from the url', async () => {
    const { component, requestParams, currentUrl } = await create(
      undefined,
      '/devices?page=3&size=100&inactive=true',
    );

    expect(requestParams()).toEqual({
      page: { page: 2, size: 100 },
      includeInactiveDevices: true,
    });
    expect(component.showInactiveDevices()).toBe(true);
    expect(currentUrl()).toBe('/devices?page=3&size=100&inactive=true');
  });

  it('replaces invalid values in the url', async () => {
    const { currentUrl } = await create(undefined, '/devices?page=-2&size=7&inactive=maybe');

    expect(currentUrl()).toBe('/devices?page=1&size=25&inactive=false');
  });

  it('requests inactive devices from the first page when the toggle is switched on', async () => {
    const { harness, component, requestParams, currentUrl } = await create(
      undefined,
      '/devices?page=3&size=25&inactive=false',
    );

    component.toggleInactiveDevices(true);
    await harness.fixture.whenStable();

    expect(component.showInactiveDevices()).toBe(true);
    expect(requestParams()).toEqual({ page: { page: 0, size: 25 }, includeInactiveDevices: true });
    expect(currentUrl()).toBe('/devices?page=1&size=25&inactive=true');
  });

  it('requests the page selected in the datagrid', async () => {
    const { harness, component, requestParams, currentUrl } = await create();

    component.refresh({ page: { size: 25, current: 3 } });
    await harness.fixture.whenStable();

    expect(requestParams()).toMatchObject({ page: { page: 2, size: 25 } });
    expect(currentUrl()).toBe('/devices?page=3&size=25&inactive=false');
  });

  it('goes back to the first page when the page size changes', async () => {
    const { harness, component, requestParams, currentUrl } = await create(
      undefined,
      '/devices?page=3&size=25&inactive=true',
    );

    component.refresh({ page: { size: 100, current: 3 } });
    await harness.fixture.whenStable();

    expect(requestParams()).toMatchObject({ page: { page: 0, size: 100 } });
    expect(currentUrl()).toBe('/devices?page=1&size=100&inactive=true');
  });

  it('keeps the page size when the grid reports none', async () => {
    const { harness, component, requestParams } = await create();

    component.refresh({ page: {} });
    await harness.fixture.whenStable();

    expect(requestParams()).toMatchObject({ page: { page: 0, size: 25 } });
  });

  it('shows a row with a link for every device of the page', async () => {
    const { harness } = await create({
      content: [device(1), device(2, 'iPad Air')],
      page: { totalPages: 1, totalElements: 2 },
    });

    const links = Array.from<HTMLAnchorElement>(
      harness.routeNativeElement!.querySelectorAll('clr-dg-row a'),
    );
    expect(links.map((link) => link.textContent.trim())).toEqual(['#1', '#2']);
    expect(links.map((link) => link.getAttribute('href'))).toEqual(['/devices/1', '/devices/2']);
  });

  it('shows no rows before anything was loaded', async () => {
    const { harness } = await create(undefined);

    expect(harness.routeNativeElement!.querySelectorAll('clr-dg-row').length).toBe(0);
  });
});
