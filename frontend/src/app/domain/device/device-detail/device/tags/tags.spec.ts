import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DeviceBaseDetailsResponse, DeviceTagsControllerService } from '@api/device';
import { of } from 'rxjs';
import { fakeResource } from '../../../../../../testing/fake-resource';
import { Tags } from './tags';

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
  serialNumber: 'C02ABCDE1234',
  batteryMaximumCapacity: 88,
  batteryCycleCount: 150,
  batteryStatus: { id: 2, name: 'Not replaced' },
} as DeviceBaseDetailsResponse;

describe('Tags', () => {
  const getRemainingTagsResource = vi.fn();
  const addTag = vi.fn();
  const removeTag = vi.fn();
  let fixture: ComponentFixture<Tags>;
  let component: Tags;
  let changed: number;

  beforeEach(() => {
    getRemainingTagsResource
      .mockReset()
      .mockImplementation(() => fakeResource([{ id: 5, name: 'Fragile' }]));
    addTag.mockReset().mockReturnValue(of(undefined));
    removeTag.mockReset().mockReturnValue(of(undefined));
    TestBed.configureTestingModule({
      providers: [
        {
          provide: DeviceTagsControllerService,
          useValue: { getRemainingTagsResource, addTag, removeTag },
        },
      ],
    });

    fixture = TestBed.createComponent(Tags);
    fixture.componentRef.setInput('device', DEVICE);
    component = fixture.componentInstance;
    changed = 0;
    component.changed.subscribe(() => changed++);
    fixture.detectChanges();
  });

  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it('requests the remaining tags only while editing', () => {
    const params = getRemainingTagsResource.mock.calls[0][0] as () => unknown;
    expect(params()).toBeUndefined();

    component.activateTagEditMode();

    expect(params()).toEqual({ deviceId: 7 });
    expect(component.remainingDeviceTags()).toEqual([{ id: 5, name: 'Fragile' }]);
  });

  it('starts editing without a selected tag', () => {
    component.activateTagEditMode();

    expect(component.tagEditModeActive()).toBe(true);
    expect(component.tagForm.valid).toBe(false);
  });

  it('adds the selected tag and reports the change', () => {
    component.activateTagEditMode();
    component.tagForm.setValue({ newTagId: 5 });

    component.addTag();

    expect(addTag).toHaveBeenCalledWith(7, { tagId: 5 });
    expect(component.tagEditModeActive()).toBe(false);
    expect(changed).toBe(1);
  });

  it('removes a tag after confirmation', () => {
    vi.stubGlobal(
      'confirm',
      vi.fn(() => true),
    );

    component.removeTag(5);

    expect(removeTag).toHaveBeenCalledWith(7, 5);
    expect(changed).toBe(1);
  });

  it('keeps the tag when the removal is not confirmed', () => {
    vi.stubGlobal(
      'confirm',
      vi.fn(() => false),
    );

    component.removeTag(5);

    expect(removeTag).not.toHaveBeenCalled();
    expect(changed).toBe(0);
  });
});
