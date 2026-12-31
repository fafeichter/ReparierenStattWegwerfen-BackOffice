import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DeviceBaseDetailsResponse, DeviceHardwareControllerService } from '@api/device';
import { of } from 'rxjs';
import { FakeStompService } from '../../../../../../testing/fake-stomp-service';
import { StompService } from '../../../../../websocket/stomp-service';
import { SerialNumber } from './serial-number';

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

describe('SerialNumber', () => {
  const updateSerialNumber = vi.fn();
  let fixture: ComponentFixture<SerialNumber>;
  let component: SerialNumber;
  let stomp: FakeStompService;

  beforeEach(() => {
    updateSerialNumber.mockReset().mockReturnValue(of(undefined));
    stomp = new FakeStompService();
    TestBed.configureTestingModule({
      providers: [
        { provide: StompService, useValue: stomp },
        { provide: DeviceHardwareControllerService, useValue: { updateSerialNumber } },
      ],
    });

    fixture = TestBed.createComponent(SerialNumber);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.componentRef.setInput('device', DEVICE);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('starts editing with the current serial number', () => {
    component.activateSerialNumberEditMode();

    expect(component.serialNumberEditModeActive()).toBe(true);
    expect(component.serialNumberForm.value).toEqual({ newSerialNumber: 'C02ABCDE1234' });
  });

  it('accepts 10 to 12 upper case letters and digits', () => {
    const serialNumber = component.serialNumberForm.controls.newSerialNumber;

    for (const invalid of ['', 'C02ABCDE1', 'C02ABCDE12345', 'c02abcde1234', 'C02-BCDE1234']) {
      serialNumber.setValue(invalid);
      expect(serialNumber.valid, invalid).toBe(false);
    }
    serialNumber.setValue('C02ABCDE12');
    expect(serialNumber.valid).toBe(true);
  });

  it('saves the trimmed serial number', () => {
    component.activateSerialNumberEditMode();
    component.serialNumberForm.setValue({ newSerialNumber: ' C02ABCDE9999 ' });

    component.changeSerialNumber();

    expect(updateSerialNumber).toHaveBeenCalledWith(7, { serialNumber: 'C02ABCDE9999' });
    expect(component.serialNumberEditModeActive()).toBe(false);
    expect(component.serialNumber()).toBe('C02ABCDE1234');
  });

  it('shows the serial number pushed over the websocket', () => {
    stomp.emit('/topic/devices/7/serial-number', 'C02ABCDE9999');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('C02ABCDE9999');
  });

  it('clears a removed serial number', () => {
    stomp.emit('/topic/devices/7/serial-number', null);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).not.toContain('C02ABCDE1234');
  });
});
