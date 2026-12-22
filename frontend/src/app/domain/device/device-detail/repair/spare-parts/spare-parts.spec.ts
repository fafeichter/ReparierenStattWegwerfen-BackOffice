import { TestBed } from '@angular/core/testing';
import { DeviceSparePartsControllerService } from '@api/device';
import { of } from 'rxjs';
import { fakeResource } from '../../../../../../testing/fake-resource';
import { writableResource } from '../../../../../../testing/writable-resource';
import { SpareParts } from './spare-parts';

describe('SpareParts', () => {
  const addDeviceSparePart = vi.fn();
  const deleteDeviceSparePart = vi.fn();
  const getAvailableSparePartsForDeviceResource = vi.fn();
  const resource = writableResource<Record<string, unknown>[]>(undefined);

  function create() {
    resource.value.set([
      { deviceSparePartId: 1, priceNetto: 10.1 },
      { deviceSparePartId: 2, priceNetto: 20.2 },
    ]);
    resource.reload.mockReset();
    addDeviceSparePart.mockReset().mockReturnValue(of(undefined));
    deleteDeviceSparePart.mockReset().mockReturnValue(of(undefined));
    getAvailableSparePartsForDeviceResource
      .mockReset()
      .mockImplementation(() => fakeResource([{ id: 9, name: 'Display' }]));
    TestBed.configureTestingModule({
      providers: [
        {
          provide: DeviceSparePartsControllerService,
          useValue: {
            getDeviceSparePartsResource: vi.fn(() => resource),
            getAvailableSparePartsForDeviceResource,
            addDeviceSparePart,
            deleteDeviceSparePart,
          },
        },
      ],
    });
    const fixture = TestBed.createComponent(SpareParts);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.detectChanges();

    return fixture.componentInstance;
  }

  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it('sums the costs in cents without rounding errors', () => {
    const component = create();

    expect(component.deviceSpareParts()).toHaveLength(2);
    expect(component.totalSparePartsCost()).toBe(30.3);
  });

  it('has no costs without spare parts', () => {
    const component = create();
    resource.value.set([]);

    expect(component.totalSparePartsCost()).toBe(0);
  });

  it('requests the available spare parts only while the form is open', () => {
    const component = create();
    const params = getAvailableSparePartsForDeviceResource.mock.calls[0][0] as () => unknown;
    expect(params()).toBeUndefined();

    component.sparePartEditModeActive.set(true);

    expect(params()).toEqual({ deviceId: 7 });
    expect(component.availableSpareParts()).toEqual([{ id: 9, name: 'Display' }]);
  });

  it('validates the spare part and a price of at least one cent', () => {
    const component = create();
    component.form.setValue({ sparePartId: 9, priceNetto: 0 });
    expect(component.form.valid).toBe(false);

    component.form.setValue({ sparePartId: 9, priceNetto: 0.01 });
    expect(component.form.valid).toBe(true);
  });

  it('saves a spare part, closes the form and reloads the list', () => {
    const component = create();
    component.sparePartEditModeActive.set(true);
    component.form.setValue({ sparePartId: 9, priceNetto: 12.5 });

    component.saveSparePart();

    expect(addDeviceSparePart).toHaveBeenCalledWith(7, { sparePartId: 9, priceNetto: 12.5 });
    expect(component.sparePartEditModeActive()).toBe(false);
    expect(resource.reload).toHaveBeenCalled();
  });

  it('removes a confirmed spare part from the list', () => {
    vi.stubGlobal(
      'confirm',
      vi.fn(() => true),
    );
    const component = create();

    component.deleteDeviceSparePart(1);

    expect(deleteDeviceSparePart).toHaveBeenCalledWith(7, 1);
    expect(component.deviceSpareParts()).toEqual([{ deviceSparePartId: 2, priceNetto: 20.2 }]);
  });

  it('keeps the spare part when the removal is not confirmed', () => {
    vi.stubGlobal(
      'confirm',
      vi.fn(() => false),
    );
    const component = create();

    component.deleteDeviceSparePart(1);

    expect(deleteDeviceSparePart).not.toHaveBeenCalled();
    expect(component.deviceSpareParts()).toHaveLength(2);
  });
});
