import { TestBed } from '@angular/core/testing';
import { OidcSecurityService } from 'angular-auth-oidc-client';
import { RxStomp, RxStompState } from '@stomp/rx-stomp';
import { MockInstance } from 'vitest';
import { of, Subject, throwError } from 'rxjs';
import { StompService } from './stomp-service';
import { stompConfig, stompTokenConfig } from './stomp.config';

const OPEN = RxStompState.OPEN;
const CLOSED = RxStompState.CLOSED;
const NOW = new Date('2026-12-21T10:00:00Z');

describe('StompService', () => {
  const oidc = {
    getAccessToken: vi.fn(),
    forceRefreshSession: vi.fn(),
    getPayloadFromAccessToken: vi.fn(),
    authorize: vi.fn(),
  };

  let service: StompService;
  let rxStomp: RxStomp;
  let configure: MockInstance<RxStomp['configure']>;
  let activate: MockInstance<RxStomp['activate']>;
  let deactivate: MockInstance<RxStomp['deactivate']>;
  let watch: MockInstance<RxStomp['watch']>;

  function secondsFromNow(seconds: number): number {
    return NOW.getTime() / 1000 + seconds;
  }

  function givenToken(token: string | null, exp: number | null): void {
    oidc.getAccessToken.mockReturnValue(of(token));
    oidc.getPayloadFromAccessToken.mockReturnValue(of(exp === null ? {} : { exp }));
  }

  async function beforeConnect(): Promise<void> {
    const options = configure.mock.calls[0][0] as { beforeConnect: () => Promise<void> };
    await options.beforeConnect();
  }

  function createService(): void {
    TestBed.configureTestingModule({
      providers: [{ provide: OidcSecurityService, useValue: oidc }],
    });
    service = TestBed.inject(StompService);
    rxStomp = (service as unknown as { rxStomp: RxStomp }).rxStomp;
  }

  beforeEach(() => {
    vi.useFakeTimers({ now: NOW });
    configure = vi.spyOn(RxStomp.prototype, 'configure').mockImplementation(() => undefined);
    activate = vi.spyOn(RxStomp.prototype, 'activate').mockImplementation(() => undefined);
    deactivate = vi.spyOn(RxStomp.prototype, 'deactivate').mockResolvedValue(undefined);
    watch = vi.spyOn(RxStomp.prototype, 'watch');
    Object.values(oidc).forEach((fn) => fn.mockReset());
    createService();
  });

  afterEach(() => {
    vi.restoreAllMocks();
    vi.useRealTimers();
  });

  it('configures the connection with the shared stomp configuration', () => {
    expect(configure).toHaveBeenCalledTimes(1);
    expect(configure.mock.calls[0][0]).toMatchObject(stompConfig);
  });

  it('activates and deactivates the connection', async () => {
    service.connect();
    await service.disconnect();

    expect(activate).toHaveBeenCalledTimes(1);
    expect(deactivate).toHaveBeenCalledTimes(1);
  });

  it('reports the connection state', () => {
    expect(service.connected()).toBe(false);

    rxStomp.connectionState$.next(OPEN);
    expect(service.connected()).toBe(true);

    rxStomp.connectionState$.next(CLOSED);
    expect(service.connected()).toBe(false);
  });

  it('streams the parsed body of the messages of a destination', () => {
    const messages = new Subject<{ body: string }>();
    watch.mockReturnValue(messages as unknown as ReturnType<RxStomp['watch']>);
    const received: { deviceId: number }[] = [];

    service
      .stream<{ deviceId: number }>('/topic/devices/ordered')
      .subscribe((m) => received.push(m));
    messages.next({ body: '{"deviceId":7}' });
    messages.next({ body: '{"deviceId":8}' });

    expect(watch).toHaveBeenCalledWith({ destination: '/topic/devices/ordered' });
    expect(received).toEqual([{ deviceId: 7 }, { deviceId: 8 }]);
  });

  describe('beforeConnect', () => {
    it('connects with the current token while it is valid long enough', async () => {
      givenToken('current', secondsFromNow(stompTokenConfig.minValiditySeconds + 60));

      await beforeConnect();

      expect(oidc.forceRefreshSession).not.toHaveBeenCalled();
      expect(configure).toHaveBeenLastCalledWith({
        connectHeaders: { Authorization: 'Bearer current' },
      });
      expect(oidc.authorize).not.toHaveBeenCalled();
    });

    it('refreshes the session when the token is about to expire', async () => {
      givenToken('old', secondsFromNow(stompTokenConfig.minValiditySeconds - 5));
      oidc.forceRefreshSession.mockReturnValue(of({ isAuthenticated: true, accessToken: 'fresh' }));

      await beforeConnect();

      expect(oidc.forceRefreshSession).toHaveBeenCalledTimes(1);
      expect(configure).toHaveBeenLastCalledWith({
        connectHeaders: { Authorization: 'Bearer fresh' },
      });
    });

    it('refreshes the session when there is no token yet', async () => {
      givenToken(null, null);
      oidc.forceRefreshSession.mockReturnValue(of({ isAuthenticated: true, accessToken: 'fresh' }));

      await beforeConnect();

      expect(configure).toHaveBeenLastCalledWith({
        connectHeaders: { Authorization: 'Bearer fresh' },
      });
    });

    it('refreshes the session when the expiry of the token is unknown', async () => {
      givenToken('current', null);
      oidc.forceRefreshSession.mockReturnValue(of({ isAuthenticated: true, accessToken: 'fresh' }));

      await beforeConnect();

      expect(oidc.forceRefreshSession).toHaveBeenCalledTimes(1);
    });

    it('starts the login when the refresh does not authenticate', async () => {
      givenToken(null, null);
      oidc.forceRefreshSession.mockReturnValue(of({ isAuthenticated: false, accessToken: '' }));

      await beforeConnect();

      expect(oidc.authorize).toHaveBeenCalledTimes(1);
      expect(configure).toHaveBeenCalledTimes(1);
    });

    it('starts the login when reading the token fails', async () => {
      oidc.getAccessToken.mockReturnValue(throwError(() => new Error('no storage')));

      await beforeConnect();

      expect(oidc.authorize).toHaveBeenCalledTimes(1);
    });

    it('starts the login when the refresh fails', async () => {
      givenToken(null, null);
      oidc.forceRefreshSession.mockReturnValue(throwError(() => new Error('refresh failed')));

      await beforeConnect();

      expect(oidc.authorize).toHaveBeenCalledTimes(1);
    });

    it('ignores an expiry that is not a number', async () => {
      oidc.getAccessToken.mockReturnValue(of('current'));
      oidc.getPayloadFromAccessToken.mockReturnValue(of({ exp: 'soon' }));
      oidc.forceRefreshSession.mockReturnValue(of({ isAuthenticated: true, accessToken: 'fresh' }));

      await beforeConnect();

      expect(oidc.forceRefreshSession).toHaveBeenCalledTimes(1);
    });
  });

  describe('scheduled reconnect', () => {
    async function connectWithTokenExpiringIn(seconds: number): Promise<void> {
      givenToken('current', secondsFromNow(seconds));
      oidc.forceRefreshSession.mockReturnValue(of({ isAuthenticated: true, accessToken: 'fresh' }));
      await beforeConnect();
      rxStomp.connectionState$.next(OPEN);
    }

    it('reconnects shortly before the token of the connection expires', async () => {
      await connectWithTokenExpiringIn(3600);
      const delayMs = (3600 - stompTokenConfig.reconnectMarginSeconds) * 1000;

      await vi.advanceTimersByTimeAsync(delayMs - 1);
      expect(deactivate).not.toHaveBeenCalled();

      await vi.advanceTimersByTimeAsync(1);
      expect(deactivate).toHaveBeenCalledTimes(1);
      expect(activate).toHaveBeenCalledTimes(1);
    });

    it('waits at least the minimum delay when the token is almost expired', async () => {
      await connectWithTokenExpiringIn(5);

      await vi.advanceTimersByTimeAsync(stompTokenConfig.minReconnectMs - 1);
      expect(deactivate).not.toHaveBeenCalled();

      await vi.advanceTimersByTimeAsync(1);
      expect(deactivate).toHaveBeenCalledTimes(1);
    });

    it('uses the fallback delay when the token expiry is unknown', async () => {
      rxStomp.connectionState$.next(OPEN);

      await vi.advanceTimersByTimeAsync(stompTokenConfig.fallbackReconnectMs - 1);
      expect(deactivate).not.toHaveBeenCalled();

      await vi.advanceTimersByTimeAsync(1);
      expect(deactivate).toHaveBeenCalledTimes(1);
      expect(activate).toHaveBeenCalledTimes(1);
    });

    it('cancels the scheduled reconnect when the connection closes', async () => {
      await connectWithTokenExpiringIn(3600);

      rxStomp.connectionState$.next(CLOSED);
      await vi.advanceTimersByTimeAsync(3600 * 1000);

      expect(deactivate).not.toHaveBeenCalled();
    });

    it('does not schedule anything while the connection is not open', async () => {
      rxStomp.connectionState$.next(CLOSED);

      await vi.advanceTimersByTimeAsync(stompTokenConfig.fallbackReconnectMs * 2);

      expect(deactivate).not.toHaveBeenCalled();
    });
  });
});
