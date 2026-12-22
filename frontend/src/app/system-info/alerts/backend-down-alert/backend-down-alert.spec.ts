import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { environment } from '../../../../environments/environment';
import { BackendDownAlert } from './backend-down-alert';

const HEALTH_URL = `${environment.backendRestUrl}/actuator/health`;

describe('BackendDownAlert', () => {
  let http: HttpTestingController;
  let fixture: ComponentFixture<BackendDownAlert>;

  beforeEach(() => {
    vi.useFakeTimers({ toFake: ['setInterval', 'clearInterval'] });
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(BackendDownAlert);
    fixture.detectChanges();
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  async function answer(status: string): Promise<void> {
    http.expectOne(HEALTH_URL).flush({ status });
    await fixture.whenStable();
  }

  it('assumes the backend is up until it answered', () => {
    expect(fixture.componentInstance.isBackendDown()).toBe(false);
  });

  it('is up when the health status is UP', async () => {
    await answer('UP');

    expect(fixture.componentInstance.isBackendDown()).toBe(false);
  });

  it('is down for every other health status', async () => {
    await answer('OUT_OF_SERVICE');

    expect(fixture.componentInstance.isBackendDown()).toBe(true);
  });

  it('is down when the health request fails', async () => {
    http.expectOne(HEALTH_URL).flush('', { status: 503, statusText: 'Service Unavailable' });
    await fixture.whenStable();

    expect(fixture.componentInstance.isBackendDown()).toBe(true);
  });

  it('checks the health again every 10 seconds', async () => {
    await answer('UP');

    vi.advanceTimersByTime(10_000);
    fixture.detectChanges();

    http.expectOne(HEALTH_URL).flush({ status: 'DOWN' });
    await fixture.whenStable();
    expect(fixture.componentInstance.isBackendDown()).toBe(true);
  });

  it('stops polling when it is destroyed', async () => {
    await answer('UP');

    fixture.destroy();
    vi.advanceTimersByTime(30_000);

    http.expectNone(HEALTH_URL);
  });

  it('provides the alert text', () => {
    expect(fixture.componentInstance.content()).toBeDefined();
  });
});
