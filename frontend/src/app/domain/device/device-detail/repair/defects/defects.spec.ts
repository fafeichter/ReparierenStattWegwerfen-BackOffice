import { TestBed } from '@angular/core/testing';
import { DeviceDefectsControllerService } from '@api/device';
import { of } from 'rxjs';
import { writableResource } from '../../../../../../testing/writable-resource';
import { Defects } from './defects';

describe('Defects', () => {
  const confirmReportedDefect = vi.fn();
  const resource = writableResource<Record<string, unknown>>({
    reportedDefect: 'Broken display',
    reportedDefectConfirmed: false,
    correctedDefect: 'Display is fine',
  });

  function create() {
    resource.value.set({
      reportedDefect: 'Broken display',
      reportedDefectConfirmed: false,
      correctedDefect: 'Display is fine',
    });
    confirmReportedDefect.mockReset().mockReturnValue(of(undefined));
    TestBed.configureTestingModule({
      providers: [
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

  it('confirms the reported defect and drops the corrected one', () => {
    const fixture = create();

    fixture.componentInstance.confirmReportedDefect();

    expect(confirmReportedDefect).toHaveBeenCalledWith(7);
    expect(fixture.componentInstance.deviceDefects()).toEqual({
      reportedDefect: 'Broken display',
      reportedDefectConfirmed: true,
      correctedDefect: undefined,
    });
  });
});
