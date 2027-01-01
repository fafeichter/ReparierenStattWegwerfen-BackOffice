import { TestBed } from '@angular/core/testing';
import { DeviceDefectsControllerService } from '@api/device';
import { of } from 'rxjs';
import { FakeStompService } from '../../../../../../testing/fake-stomp-service';
import { writableResource } from '../../../../../../testing/writable-resource';
import { StompService } from '../../../../../websocket/stomp-service';
import { Defects } from './defects';

describe('Defects', () => {
  const confirmReportedDefect = vi.fn();
  const resource = writableResource<Record<string, unknown>>({
    reportedDefect: 'Broken display',
    reportedDefectConfirmed: false,
    correctedDefect: 'Display is fine',
  });

  let stomp: FakeStompService;

  function create() {
    resource.value.set({
      reportedDefect: 'Broken display',
      reportedDefectConfirmed: false,
      correctedDefect: 'Display is fine',
    });
    confirmReportedDefect.mockReset().mockReturnValue(of(undefined));
    stomp = new FakeStompService();
    TestBed.configureTestingModule({
      providers: [
        { provide: StompService, useValue: stomp },
        {
          provide: DeviceDefectsControllerService,
          useValue: {
            getDeviceDefectDetailsResource: vi.fn(() => resource),
            confirmReportedDefect,
            updateDefects: vi.fn(),
          },
        },
      ],
    });
    const fixture = TestBed.createComponent(Defects);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.detectChanges();

    return fixture;
  }

  it('exposes the defects of the device', () => {
    const fixture = create();

    expect(fixture.componentInstance.deviceDefects()).toEqual({
      reportedDefect: 'Broken display',
      reportedDefectConfirmed: false,
      correctedDefect: 'Display is fine',
    });
    expect(fixture.nativeElement.textContent).toContain('Broken display');
  });

  it('shows the defects pushed over the websocket', () => {
    const fixture = create();

    stomp.emit('/topic/devices/7/defects', {
      reportedDefect: 'Broken keyboard',
      reportedDefectConfirmed: true,
      correctedDefect: null,
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Broken keyboard');
    expect(fixture.nativeElement.textContent).toContain('✓ Confirmed');
    expect(fixture.nativeElement.textContent).not.toContain('Display is fine');
  });

  it('confirms the reported defect and leaves the defects to the websocket', () => {
    const fixture = create();

    fixture.componentInstance.confirmReportedDefect();

    expect(confirmReportedDefect).toHaveBeenCalledWith(7);
    expect(fixture.componentInstance.deviceDefects()).toEqual({
      reportedDefect: 'Broken display',
      reportedDefectConfirmed: false,
      correctedDefect: 'Display is fine',
    });
  });
});
