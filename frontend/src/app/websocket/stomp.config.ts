import { ReconnectionTimeMode } from '@stomp/stompjs';
import { environment } from '../../environments/environment';
import { RxStompConfig } from '@stomp/rx-stomp';

export const stompConfig: RxStompConfig = {
  brokerURL: environment.backendWebSocketUrl,
  reconnectDelay: 1_000,
  maxReconnectDelay: 60_000,
  reconnectTimeMode: ReconnectionTimeMode.EXPONENTIAL,
  heartbeatIncoming: 10_000,
  heartbeatOutgoing: 10_000,
};

export const stompTokenConfig = {
  /** Refresh the token if it has less than this many seconds left. */
  minValiditySeconds: 30,
  /** Reconnect this many seconds before the connection's token expires. */
  reconnectMarginSeconds: 15,
  /** Reconnect delay when the token expiry is unknown. */
  fallbackReconnectMs: 60_000,
  /** Lower bound for the scheduled reconnect delay. */
  minReconnectMs: 1_000,
};
