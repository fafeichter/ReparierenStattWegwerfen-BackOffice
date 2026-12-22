import { TestBed } from '@angular/core/testing';
import { DeviceActivityControllerService } from '@api/device';
import { fakeResource } from '../../../../../testing/fake-resource';
import { FakeStompService } from '../../../../../testing/fake-stomp-service';
import { NAV_ITEM, textOf } from '../../../../../testing/card';
import { StompService } from '../../../../websocket/stomp-service';
import { Activity } from './activity';

function activity(id: number, date: string, action = `Action ${id}`) {
  return { deviceActivityId: id, date, action, value: `Value ${id}`, actor: 'Fabian' };
}

describe('Activity', () => {
  let stomp: FakeStompService;

  function create(activities: unknown[]) {
    stomp = new FakeStompService();
    TestBed.configureTestingModule({
      providers: [
        { provide: StompService, useValue: stomp },
        {
          provide: DeviceActivityControllerService,
          useValue: { getActivitiesForDeviceResource: vi.fn(() => fakeResource(activities)) },
        },
      ],
    });
    const fixture = TestBed.createComponent(Activity);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.componentRef.setInput('navItem', NAV_ITEM);
    fixture.detectChanges();

    return fixture;
  }

  function actions(fixture: ReturnType<typeof create>): string[] {
    const cells = fixture.nativeElement.querySelectorAll('tbody tr td:first-child');

    return Array.from(cells as NodeListOf<HTMLElement>).map((cell) => cell.textContent!.trim());
  }

  it('lists the newest activity first', () => {
    const fixture = create([
      activity(1, '2026-12-01T10:00:00Z'),
      activity(3, '2026-12-03T10:00:00Z'),
      activity(2, '2026-12-02T10:00:00Z'),
    ]);

    expect(actions(fixture)).toEqual(['Action 3', 'Action 2', 'Action 1']);
  });

  it('puts the higher id first when the dates are equal', () => {
    const fixture = create([
      activity(1, '2026-12-01T10:00:00Z'),
      activity(2, '2026-12-01T10:00:00Z'),
    ]);

    expect(actions(fixture)).toEqual(['Action 2', 'Action 1']);
  });

  it('shows ten rows and expands on demand', () => {
    const many = Array.from({ length: 12 }, (_, index) =>
      activity(index + 1, `2026-12-${String(index + 1).padStart(2, '0')}T10:00:00Z`),
    );
    const fixture = create(many);
    const toggle = fixture.nativeElement.querySelector('.toggle-rows') as HTMLButtonElement;

    expect(actions(fixture)).toHaveLength(10);
    expect(textOf(fixture)).toContain('Show 2 more');

    toggle.click();
    fixture.detectChanges();

    expect(actions(fixture)).toHaveLength(12);
    expect(textOf(fixture)).toContain('Show less');
  });

  it('has no toggle for a short list', () => {
    const fixture = create([activity(1, '2026-12-01T10:00:00Z')]);

    expect(fixture.nativeElement.querySelector('.toggle-rows')).toBeNull();
  });

  it('adds activities pushed through the websocket and replaces known ones', () => {
    const fixture = create([activity(1, '2026-12-01T10:00:00Z')]);

    stomp.emit('/topic/devices/7/activities', activity(2, '2026-12-02T10:00:00Z'));
    stomp.emit('/topic/devices/7/activities', activity(1, '2026-12-01T10:00:00Z', 'Changed'));
    fixture.detectChanges();

    expect(actions(fixture)).toEqual(['Action 2', 'Changed']);
  });
});
