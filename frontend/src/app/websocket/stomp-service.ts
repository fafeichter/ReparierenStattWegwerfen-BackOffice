import { inject, Injectable } from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { RxStomp, RxStompState } from '@stomp/rx-stomp';
import { OidcSecurityService } from 'angular-auth-oidc-client';
import { EMPTY, firstValueFrom, map, Observable, switchMap, timer } from 'rxjs';
import { stompConfig, stompTokenConfig } from './stomp.config';

function tokenExp(token: string): number | null {
  try {
    const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(payload)).exp ?? null;
  } catch {
    return null;
  }
}

@Injectable({ providedIn: 'root' })
export class StompService {
  private readonly oidc = inject(OidcSecurityService);
  private readonly rxStomp = new RxStomp();

  readonly connected = toSignal(
    this.rxStomp.connectionState$.pipe(map((state) => state === RxStompState.OPEN)),
    { initialValue: false },
  );
  private connectionTokenExp: number | null = null;

  constructor() {
    this.rxStomp.configure({
      ...stompConfig,

      beforeConnect: async () => {
        const token = await this.getFreshToken();

        if (!token) {
          this.oidc.authorize();
          return;
        }

        this.connectionTokenExp = tokenExp(token);
        this.rxStomp.configure({
          connectHeaders: { Authorization: `Bearer ${token}` },
        });
      },
    });

    this.rxStomp.connectionState$
      .pipe(
        switchMap((s) => (s === RxStompState.OPEN ? timer(this.msUntilReconnect()) : EMPTY)),
        takeUntilDestroyed(),
      )
      .subscribe(() => void this.reconnect());
  }

  connect(): void {
    this.rxStomp.activate();
  }

  disconnect(): Promise<void> {
    return this.rxStomp.deactivate();
  }

  stream<T>(destination: string): Observable<T> {
    return this.rxStomp
      .watch({ destination })
      .pipe(map((message) => JSON.parse(message.body) as T));
  }

  private async getFreshToken(): Promise<string | null> {
    try {
      const current = await firstValueFrom(this.oidc.getAccessToken());

      if (current && this.secondsLeft(current) >= stompTokenConfig.minValiditySeconds) {
        return current;
      }

      const result = await firstValueFrom(this.oidc.forceRefreshSession());

      return result.isAuthenticated && result.accessToken ? result.accessToken : null;
    } catch {
      return null;
    }
  }

  private secondsLeft(token: string): number {
    const exp = tokenExp(token);

    return exp === null ? 0 : exp - Date.now() / 1000;
  }

  private msUntilReconnect(): number {
    if (this.connectionTokenExp === null) {
      return stompTokenConfig.fallbackReconnectMs;
    }

    const ms =
      (this.connectionTokenExp - stompTokenConfig.reconnectMarginSeconds) * 1000 - Date.now();

    return Math.max(ms, stompTokenConfig.minReconnectMs);
  }

  private async reconnect(): Promise<void> {
    await this.rxStomp.deactivate();
    this.rxStomp.activate();
  }
}
