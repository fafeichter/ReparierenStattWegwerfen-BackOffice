import { TestBed } from '@angular/core/testing';
import { SystemInfoControllerService } from '@api/system';
import { fakeResource } from '../../../testing/fake-resource';
import { NAV_ITEM, textOf } from '../../../testing/card';
import { stompConfig } from '../../websocket/stomp.config';
import { StompService } from '../../websocket/stomp-service';
import { Websocket } from './websocket';

describe('Websocket', () => {
  function render(systemInfo?: object, connected = false) {
    TestBed.configureTestingModule({
      providers: [
        {
          provide: SystemInfoControllerService,
          useValue: { getSystemInfoResource: () => fakeResource(systemInfo) },
        },
        { provide: StompService, useValue: { connected: () => connected } },
      ],
    });

    const fixture = TestBed.createComponent(Websocket);
    fixture.componentRef.setInput('navItem', NAV_ITEM);
    fixture.detectChanges();

    return fixture;
  }

  it('shows the navigation item as card title', () => {
    expect(textOf(render())).toContain('Card Label');
  });

  it('shows the configuration of the stomp client', () => {
    const text = textOf(render());

    expect(text).toContain(`URL: ${stompConfig.brokerURL}`);
    expect(text).toContain('Incoming Interval: 10000 ms');
    expect(text).toContain('Delay: 1000 ms');
  });

  it('shows a connected client', () => {
    expect(textOf(render(undefined, true))).toContain('Connection Status: connected');
  });

  it('shows a client that is not connected', () => {
    expect(textOf(render(undefined, false))).not.toContain('Connection Status: connected');
  });

  it('lists user sessions and subscribed topics of the backend', () => {
    const fixture = render({
      webSocket: {
        stomp: {
          activeSessions: 3,
          userSessions: { max: ['s1', 's2'] },
          subscribedTopics: { '/topic/devices/ordered': 2 },
        },
      },
    });

    const text = textOf(fixture);
    expect(text).toContain('Active Sessions: 3');
    expect(text).toContain('max: 2');
    expect(text).toContain('/topic/devices/ordered: 2');
    expect(fixture.componentInstance.hasUserSessions()).toBe(true);
    expect(fixture.componentInstance.hasSubscribedTopics()).toBe(true);
  });

  it('knows when there are no sessions or topics', () => {
    const fixture = render({ webSocket: { stomp: { userSessions: {}, subscribedTopics: {} } } });

    expect(fixture.componentInstance.hasUserSessions()).toBe(false);
    expect(fixture.componentInstance.hasSubscribedTopics()).toBe(false);
  });
});
