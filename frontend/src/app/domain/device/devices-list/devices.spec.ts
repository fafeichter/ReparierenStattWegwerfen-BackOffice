import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { DeviceSearchControllerService } from '@api/device';
import { fakeResource } from '../../../../testing/fake-resource';
import { Devices } from './devices';

function device(deviceId: number, name = 'MacBook Pro') {
  return { deviceId, model: { name }, status: { name: 'In repair' }, earning: 10 };
}

describe('Devices', () => {
  function create(page?: object) {
    const searchResource = vi.fn((_params: () => unknown) => fakeResource(page));
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: DeviceSearchControllerService, useValue: { searchResource } },
      ],
    });

    const fixture = TestBed.createComponent(Devices);
    fixture.detectChanges();
    const requestParams = () => searchResource.mock.calls[0][0]();

    return { fixture, component: fixture.componentInstance, requestParams };
  }

  it('requests the first page without inactive devices', () => {
    const { requestParams } = create();

    expect(requestParams()).toEqual({
      page: { page: 0, size: 25 },
      includeInactiveDevices: false,
    });
  });

  it('requests inactive devices when the toggle is switched on', () => {
    const { component, requestParams } = create();

    component.toggleInactiveDevices(true);

    expect(component.showInactiveDevices()).toBe(true);
    expect(requestParams()).toMatchObject({ includeInactiveDevices: true });
  });

  it('requests the page selected in the datagrid', () => {
    const { component, requestParams } = create();

    component.refresh({ page: { size: 25, current: 3 } });

    expect(requestParams()).toMatchObject({ page: { page: 2, size: 25 } });
  });

  it('goes back to the first page when the page size changes', () => {
    const { component, requestParams } = create();
    component.refresh({ page: { size: 25, current: 3 } });

    component.refresh({ page: { size: 100, current: 3 } });

    expect(requestParams()).toMatchObject({ page: { page: 0, size: 100 } });
  });

  it('keeps the current size and page when the grid reports none', () => {
    const { component, requestParams } = create();

    component.refresh({ page: {} });

    expect(requestParams()).toMatchObject({ page: { page: 0, size: 25 } });
  });

  it('shows a row with a link for every device of the page', () => {
    const { fixture } = create({
      content: [device(1), device(2, 'iPad Air')],
      page: { totalPages: 1, totalElements: 2 },
    });

    const links = Array.from<HTMLAnchorElement>(
      fixture.nativeElement.querySelectorAll('clr-dg-row a'),
    );
    expect(links.map((link) => link.textContent.trim())).toEqual(['#1', '#2']);
    expect(links.map((link) => link.getAttribute('href'))).toEqual(['/devices/1', '/devices/2']);
  });

  it('shows no rows before anything was loaded', () => {
    const { fixture } = create(undefined);

    expect(fixture.nativeElement.querySelectorAll('clr-dg-row').length).toBe(0);
  });
});
