import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DeviceBaseDetailsResponse, DeviceHardwareControllerService } from '@api/device';
import {
  ModelAppleSiliconControllerService,
  ModelColorControllerService,
  ModelStorageControllerService,
  ModelUnifiedMemoryControllerService,
} from '@api/model';
import { of } from 'rxjs';
import { fakeResource } from '../../../../../../testing/fake-resource';
import { FakeStompService } from '../../../../../../testing/fake-stomp-service';
import { StompService } from '../../../../../websocket/stomp-service';
import { Hardware } from './hardware';

const DEVICE = {
  deviceId: 7,
  status: { id: 3, name: 'In repair' },
  model: { id: 2, name: 'MacBook Pro' },
  modelNumber: 'A2918',
  grade: { id: 1, name: 'A' },
  technicalSpecsUrl: 'https://support.apple.com',
  appleSilicon: { id: 11, name: 'M3' },
  unifiedMemory: { id: 12, name: '16 GB' },
  storage: { id: 13, name: '512 GB' },
  color: { id: 14, name: 'Silver' },
} as DeviceBaseDetailsResponse;

describe('Hardware', () => {
  const updateHardwareConfig = vi.fn();
  const getAllAppleSiliconsForModelResource = vi.fn();
  const getColorsForModelResource = vi.fn();
  const getUnifiedMemoriesForModelAndAppleSilicon = vi.fn();
  const getStoragesForModelAndAppleSilicon = vi.fn();
  let fixture: ComponentFixture<Hardware>;
  let component: Hardware;
  let stomp: FakeStompService;

  function create(device: DeviceBaseDetailsResponse) {
    fixture = TestBed.createComponent(Hardware);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.componentRef.setInput('device', device);
    component = fixture.componentInstance;
    fixture.detectChanges();
  }

  beforeEach(() => {
    updateHardwareConfig.mockReset().mockReturnValue(of(undefined));
    getAllAppleSiliconsForModelResource
      .mockReset()
      .mockImplementation(() => fakeResource([{ id: 11, name: 'M3' }]));
    getColorsForModelResource
      .mockReset()
      .mockImplementation(() => fakeResource([{ id: 14, name: 'Silver' }]));
    getUnifiedMemoriesForModelAndAppleSilicon.mockReset().mockReturnValue(
      of([
        { id: 12, name: '16 GB' },
        { id: 15, name: '24 GB' },
      ]),
    );
    getStoragesForModelAndAppleSilicon
      .mockReset()
      .mockReturnValue(of([{ id: 13, name: '512 GB' }]));
    stomp = new FakeStompService();
    TestBed.configureTestingModule({
      providers: [
        { provide: StompService, useValue: stomp },
        {
          provide: DeviceHardwareControllerService,
          useValue: { updateHardwareConfig },
        },
        {
          provide: ModelAppleSiliconControllerService,
          useValue: { getAllAppleSiliconsForModelResource },
        },
        { provide: ModelColorControllerService, useValue: { getColorsForModelResource } },
        {
          provide: ModelUnifiedMemoryControllerService,
          useValue: { getUnifiedMemoriesForModelAndAppleSilicon },
        },
        {
          provide: ModelStorageControllerService,
          useValue: { getStoragesForModelAndAppleSilicon },
        },
      ],
    });
  });

  it('requests chips and colors only while editing', () => {
    create(DEVICE);
    const siliconParams = getAllAppleSiliconsForModelResource.mock.calls[0][0] as () => unknown;
    const colorParams = getColorsForModelResource.mock.calls[0][0] as () => unknown;
    expect(siliconParams()).toBeUndefined();
    expect(colorParams()).toBeUndefined();

    component.hardwareConfigEditModeActive.set(true);

    expect(siliconParams()).toEqual({ modelId: 2 });
    expect(colorParams()).toEqual({ modelId: 2 });
    expect(component.modelAppleSilicons()).toEqual([{ id: 11, name: 'M3' }]);
    expect(component.modelColors()).toEqual([{ id: 14, name: 'Silver' }]);
  });

  it('seeds the form with the current hardware and loads the options', () => {
    create(DEVICE);

    component.activateHardwareConfigEditMode();

    expect(component.hardwareConfigEditModeActive()).toBe(true);
    expect(component.hardwareConfigForm.value).toEqual({
      newAppleSiliconId: 11,
      newMemoryId: 12,
      newStorageId: 13,
      newColorId: 14,
    });
    expect(getUnifiedMemoriesForModelAndAppleSilicon).toHaveBeenCalledWith(2, 11);
    expect(getStoragesForModelAndAppleSilicon).toHaveBeenCalledWith(2, 11);
    expect(component.modelMemories()).toEqual([
      { id: 12, name: '16 GB' },
      { id: 15, name: '24 GB' },
    ]);
    expect(component.modelStorages()).toEqual([{ id: 13, name: '512 GB' }]);
  });

  it('loads no options for a device without an apple silicon', () => {
    create({
      ...DEVICE,
      appleSilicon: undefined,
      unifiedMemory: undefined,
      storage: undefined,
      color: undefined,
    });

    component.activateHardwareConfigEditMode();

    expect(getUnifiedMemoriesForModelAndAppleSilicon).not.toHaveBeenCalled();
    expect(getStoragesForModelAndAppleSilicon).not.toHaveBeenCalled();
    expect(component.modelMemories()).toEqual([]);
    expect(component.modelStorages()).toEqual([]);
  });

  it('reloads the memories and storages for another chip', () => {
    create(DEVICE);
    component.activateHardwareConfigEditMode();
    getUnifiedMemoriesForModelAndAppleSilicon.mockClear();
    getStoragesForModelAndAppleSilicon.mockClear();
    component.hardwareConfigForm.patchValue({ newAppleSiliconId: 21 });

    component.loadMemoryOptions({ target: { value: '21' } } as unknown as Event);

    expect(getUnifiedMemoriesForModelAndAppleSilicon).toHaveBeenCalledWith(2, 21);
    expect(getStoragesForModelAndAppleSilicon).toHaveBeenCalledWith(2, 21);
  });

  it('saves the hardware', () => {
    create(DEVICE);
    component.activateHardwareConfigEditMode();
    component.hardwareConfigForm.setValue({
      newAppleSiliconId: 21,
      newMemoryId: 22,
      newStorageId: 23,
      newColorId: 24,
    });

    component.changeHardwareConfig();

    expect(updateHardwareConfig).toHaveBeenCalledWith(7, {
      modelAppleSiliconId: 21,
      modelAppleSiliconUnifiedMemoryId: 22,
      modelStorageId: 23,
      modelColorId: 24,
    });
    expect(component.hardwareConfigEditModeActive()).toBe(false);
  });

  it('shows the changed hardware pushed over the websocket', () => {
    create(DEVICE);

    stomp.emit('/topic/devices/7/apple-silicon', { id: 21, name: 'M4' });
    stomp.emit('/topic/devices/7/unified-memory', { id: 22, name: '32 GB' });
    stomp.emit('/topic/devices/7/storage', { id: 23, name: '1 TB' });
    stomp.emit('/topic/devices/7/color', { id: 24, name: 'Midnight' });
    fixture.detectChanges();

    for (const name of ['M4', '32 GB', '1 TB', 'Midnight']) {
      expect(fixture.nativeElement.textContent).toContain(name);
    }
  });

  it('clears hardware that is not set anymore', () => {
    create(DEVICE);

    stomp.emit('/topic/devices/7/color', null);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).not.toContain('Silver');
  });

  it('keeps the selection of an open form when the hardware is updated elsewhere', () => {
    create(DEVICE);
    component.activateHardwareConfigEditMode();
    component.hardwareConfigForm.patchValue({ newColorId: 24 });

    stomp.emit('/topic/devices/7/color', { id: 25, name: 'Gold' });
    fixture.detectChanges();

    expect(component.hardwareConfigForm.value.newColorId).toBe(24);
  });
});
