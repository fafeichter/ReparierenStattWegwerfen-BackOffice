import { TestBed } from '@angular/core/testing';
import { FailedAsyncEventControllerService, FailedAsyncEventResponse } from '@api/system';
import { fakeResource } from '../../../../testing/fake-resource';
import { FakeStompService } from '../../../../testing/fake-stomp-service';
import { StompService } from '../../../websocket/stomp-service';
import { AsyncEventErrorAlert } from './async-event-error-alert';

function failedEvent(id: string, publicationDate: string): FailedAsyncEventResponse {
  return {
    id,
    eventClassType: 'at.example.SomeEvent',
    publicationDate,
  } as FailedAsyncEventResponse;
}

describe('AsyncEventErrorAlert', () => {
  let stomp: FakeStompService;

  function create(initial: FailedAsyncEventResponse[]): AsyncEventErrorAlert {
    stomp = new FakeStompService();
    TestBed.configureTestingModule({
      providers: [
        { provide: StompService, useValue: stomp },
        {
          provide: FailedAsyncEventControllerService,
          useValue: { getFailedAsyncEventsResource: () => fakeResource(initial) },
        },
      ],
    });

    const fixture = TestBed.createComponent(AsyncEventErrorAlert);
    fixture.detectChanges();

    return fixture.componentInstance;
  }

  function ids(alert: AsyncEventErrorAlert): (string | undefined)[] {
    return alert.failedAsyncEvents().map((event) => event.id);
  }

  it('starts with the failed events of the initial request', () => {
    const alert = create([failedEvent('a', '2026-12-01T10:00:00')]);

    expect(ids(alert)).toEqual(['a']);
  });

  it('starts empty while nothing was loaded', () => {
    stomp = new FakeStompService();
    TestBed.configureTestingModule({
      providers: [
        { provide: StompService, useValue: stomp },
        {
          provide: FailedAsyncEventControllerService,
          useValue: { getFailedAsyncEventsResource: () => fakeResource(undefined) },
        },
      ],
    });

    const fixture = TestBed.createComponent(AsyncEventErrorAlert);
    fixture.detectChanges();

    expect(fixture.componentInstance.failedAsyncEvents()).toEqual([]);
  });

  it('adds failed events pushed over the websocket, newest first', () => {
    const alert = create([failedEvent('a', '2026-12-01T10:00:00')]);

    stomp.emit('/topic/system/events/failed', failedEvent('b', '2026-12-02T10:00:00'));
    stomp.emit('/topic/system/events/failed', failedEvent('c', '2026-11-30T10:00:00'));

    expect(ids(alert)).toEqual(['b', 'a', 'c']);
  });

  it('renders the details of an event with the content template', () => {
    create([]);
    const fixture = TestBed.createComponent(AsyncEventErrorAlert);
    fixture.detectChanges();
    const view = fixture.componentInstance.content().createEmbeddedView({
      $implicit: failedEvent('abc', '2026-12-01T10:15:30'),
    });
    view.detectChanges();

    const element = view.rootNodes.find((node) => node instanceof HTMLElement) as HTMLElement;
    const text = element.textContent!.replace(/\s+/g, ' ');

    expect(text).toContain('id=abc');
    expect(text).toContain('type=at.example.SomeEvent');
    expect(text).toContain('date=01.12.2026 10:15:30');
  });
});
