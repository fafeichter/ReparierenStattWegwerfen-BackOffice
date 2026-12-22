import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { FailedAsyncEventControllerService } from '@api/system';
import { environment } from '../../../environments/environment';
import { fakeResource } from '../../../testing/fake-resource';
import { FakeStompService } from '../../../testing/fake-stomp-service';
import { StompService } from '../../websocket/stomp-service';
import { Alerts } from './alerts';

describe('Alerts', () => {
  function render(failedEvents: object[]) {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: StompService, useValue: new FakeStompService() },
        {
          provide: FailedAsyncEventControllerService,
          useValue: { getFailedAsyncEventsResource: () => fakeResource(failedEvents) },
        },
      ],
    });

    const fixture = TestBed.createComponent(Alerts);
    fixture.detectChanges();

    return fixture;
  }

  it('shows nothing while everything is fine', () => {
    const fixture = render([]);

    expect(fixture.nativeElement.querySelector('clr-alerts')).toBeNull();
  });

  it('shows an alert when the backend is down', async () => {
    const fixture = render([]);

    TestBed.inject(HttpTestingController)
      .expectOne(`${environment.backendRestUrl}/actuator/health`)
      .flush({ status: 'DOWN' });
    await fixture.whenStable();
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('clr-alert').textContent).toContain(
      'Backend is not reachable.',
    );
  });

  it('shows one alert per failed async event', () => {
    const fixture = render([
      { id: 'a', eventClassType: 'at.example.First', publicationDate: '2026-12-01T10:00:00' },
      { id: 'b', eventClassType: 'at.example.Second', publicationDate: '2026-12-02T10:00:00' },
    ]);

    expect(fixture.nativeElement.querySelectorAll('clr-alert').length).toBe(2);
  });
});
