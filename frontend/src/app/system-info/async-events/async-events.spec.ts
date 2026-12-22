import { TestBed } from '@angular/core/testing';
import { SystemInfoControllerService } from '@api/system';
import { fakeResource } from '../../../testing/fake-resource';
import { NAV_ITEM, textOf } from '../../../testing/card';
import { AsyncEvents } from './async-events';

describe('AsyncEvents', () => {
  function render(systemInfo?: object) {
    TestBed.configureTestingModule({
      providers: [
        {
          provide: SystemInfoControllerService,
          useValue: { getSystemInfoResource: () => fakeResource(systemInfo) },
        },
      ],
    });

    const fixture = TestBed.createComponent(AsyncEvents);
    fixture.componentRef.setInput('navItem', NAV_ITEM);
    fixture.detectChanges();

    return fixture;
  }

  it('shows the navigation item as card title', () => {
    const fixture = render();

    expect(fixture.nativeElement.querySelector('clr-card').id).toBe('card-id');
    expect(textOf(fixture)).toContain('Card Label');
  });

  it('does not break without system info', () => {
    expect(() => render(undefined)).not.toThrow();
  });

  it('shows the configuration of the async events', () => {
    const fixture = render({
      asyncEvents: {
        completionMode: 'UPDATE',
        republishOutstandingEventsOnRestart: true,
        completedEventsCleanup: { deleteAfterDays: 30, schedule: '0 0 3 * * ?' },
        retry: { limit: 5, intervalMinutes: 10 },
      },
    });

    const text = textOf(fixture);
    expect(text).toContain('Completion Mode: UPDATE');
    expect(text).toContain('Republish Outstanding Events On Restart: true');
    expect(text).toContain('Delete After: 30 days');
    expect(text).toContain('Schedule: 0 0 3 * * ?');
    expect(text).toContain('Max Attempts: 5');
    expect(text).toContain('Interval: 10 minutes');
  });
});
