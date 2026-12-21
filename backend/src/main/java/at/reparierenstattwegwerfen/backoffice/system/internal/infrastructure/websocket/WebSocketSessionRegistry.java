package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.websocket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @author Fabian Feichter
 * @since 08.12.2026
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class WebSocketSessionRegistry {

	public static final CloseStatus TOKEN_EXPIRED = new CloseStatus(4401, "Token expired");
	private static final Duration AUTH_TIMEOUT = Duration.ofSeconds(10);
	private final Clock clock;
	private final Map<String, Entry> sessions = new ConcurrentHashMap<>();

	public void register(WebSocketSession session) {
		sessions.put(session.getId(), new Entry(session, clock.instant(), new AtomicReference<>()));
	}

	public void unregister(String sessionId) {
		sessions.remove(sessionId);
	}

	public void authenticated(String sessionId, Instant expiresAt) {
		Entry session = sessions.get(sessionId);
		if (session != null) {
			session.expiresAt().set(expiresAt);
		}
	}

	@Scheduled(fixedDelay = 5, timeUnit = TimeUnit.SECONDS)
	void closeExpired() {
		Instant now = clock.instant();

		for (Entry session : sessions.values()) {
			Instant sessionExpirationDate = session.expiresAt().get();

			if (sessionExpirationDate != null && now.isAfter(sessionExpirationDate)) {
				close(session.session(), TOKEN_EXPIRED);
			} else if (sessionExpirationDate == null && now.isAfter(session.connectedAt().plus(AUTH_TIMEOUT))) {
				close(session.session(), CloseStatus.POLICY_VIOLATION);
			}
		}
	}

	private void close(WebSocketSession session, CloseStatus closeStatus) {
		try {
			session.close(closeStatus);
		} catch (IOException exception) {
			log.error("Error on closing session {}", session.getId(), exception);
		} finally {
			sessions.remove(session.getId());
		}
	}

	private record Entry(WebSocketSession session, Instant connectedAt, AtomicReference<Instant> expiresAt) {
	}
}