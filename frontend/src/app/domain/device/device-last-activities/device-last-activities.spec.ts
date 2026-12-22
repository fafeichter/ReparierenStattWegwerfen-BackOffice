import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { DeviceActivityControllerService } from '@api/device';
import { fakeResource } from '../../../../testing/fake-resource';
import { FakeStompService } from '../../../../testing/fake-stomp-service';
import { StompService } from '../../../websocket/stomp-service';
import { DeviceLastActivities } from './device-last-activities';

const TOPIC = '/topic/devices/lastactivity';

function activity(deviceId: number, action = 'Status changed') {
  return { deviceId, action, actor: 'max', date: '2026-12-01T10:00:00' };
}

describe('DeviceLastActivities', () => {
  let stomp: FakeStompService;

  function create(initial?: object[]) {
    stomp = new FakeStompService();
    const getLastActivitiesResource = vi.fn((_params: () => unknown) => fakeResource(initial));
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: StompService, useValue: stomp },
        {
          provide: DeviceActivityControllerService,
          useValue: { getLastActivitiesResource },
        },
      ],
    });

    const fixture = TestBed.createComponent(DeviceLastActivities);
    fixture.detectChanges();

    return { fixture, getLastActivitiesResource };
  }

  function deviceIds(
    fixture: ReturnType<typeof create>['fixture'],
  ): (number | undefined)[] | undefined {
    return fixture.componentInstance.deviceLastActivities()?.map((entry) => entry.deviceId);
  }

  it('requests the 7 latest activities', () => {
    const { getLastActivitiesResource } = create([]);

    expect(getLastActivitiesResource.mock.calls[0][0]()).toEqual({ page: { page: 0, size: 7 } });
  });

  it('shows a link for every loaded activity', () => {
    const { fixture } = create([activity(1), activity(2)]);

    const links = Array.from<HTMLAnchorElement>(fixture.nativeElement.querySelectorAll('tr a'));
    expect(links.map((link) => link.getAttribute('href'))).toEqual(['/devices/1', '/devices/2']);
  });

  it('puts the activity of a new device on top', () => {
    const { fixture } = create([activity(1), activity(2)]);

    stomp.emit(TOPIC, activity(3));

    expect(deviceIds(fixture)).toEqual([3, 1, 2]);
  });

  it('moves a device that is already listed to the top', () => {
    const { fixture } = create([activity(1), activity(2), activity(3)]);

    stomp.emit(TOPIC, activity(3, 'Note added'));

    expect(deviceIds(fixture)).toEqual([3, 1, 2]);
    expect(fixture.componentInstance.deviceLastActivities()?.[0].action).toBe('Note added');
  });

  it('drops the oldest entry when more than 7 devices are listed', () => {
    const { fixture } = create([1, 2, 3, 4, 5, 6, 7].map((id) => activity(id)));

    stomp.emit(TOPIC, activity(8));

    expect(deviceIds(fixture)).toEqual([8, 1, 2, 3, 4, 5, 6]);
  });

  it('ignores activities as long as the initial load is not finished', () => {
    const { fixture } = create(undefined);

    stomp.emit(TOPIC, activity(1));

    expect(fixture.componentInstance.deviceLastActivities()).toBeUndefined();
  });
});
