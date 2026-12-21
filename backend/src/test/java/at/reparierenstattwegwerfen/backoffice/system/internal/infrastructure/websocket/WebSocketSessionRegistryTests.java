package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.websocket;

import org.junit.jupiter.api.Test;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class WebSocketSessionRegistryTests {

	private static final Instant START = Instant.parse("2026-12-21T10:00:00Z");

	private final Clock clock = mock(Clock.class);
	private final WebSocketSessionRegistry registry = new WebSocketSessionRegistry(clock);

	private WebSocketSession session(String sessionId) {
		WebSocketSession session = mock(WebSocketSession.class);
		when(session.getId()).thenReturn(sessionId);
		return session;
	}

	private void timeIs(Instant instant) {
		when(clock.instant()).thenReturn(instant);
	}

	@Test
	void keepsAnUnauthenticatedSessionOpenWithinTheAuthTimeout() throws IOException {
		WebSocketSession session = session("s1");
		timeIs(START);
		registry.register(session);

		timeIs(START.plusSeconds(10));
		registry.closeExpired();

		verify(session, never()).close(CloseStatus.POLICY_VIOLATION);
	}

	@Test
	void closesAnUnauthenticatedSessionAfterTheAuthTimeout() throws IOException {
		WebSocketSession session = session("s1");
		timeIs(START);
		registry.register(session);

		timeIs(START.plusSeconds(11));
		registry.closeExpired();

		verify(session).close(CloseStatus.POLICY_VIOLATION);
	}

	@Test
	void keepsAnAuthenticatedSessionUntilItsTokenExpires() throws IOException {
		WebSocketSession session = session("s1");
		timeIs(START);
		registry.register(session);
		registry.authenticated("s1", START.plusSeconds(60));

		timeIs(START.plusSeconds(60));
		registry.closeExpired();

		verify(session, never()).close(WebSocketSessionRegistry.TOKEN_EXPIRED);
		verify(session, never()).close(CloseStatus.POLICY_VIOLATION);
	}

	@Test
	void closesAnAuthenticatedSessionAfterItsTokenExpired() throws IOException {
		WebSocketSession session = session("s1");
		timeIs(START);
		registry.register(session);
		registry.authenticated("s1", START.plusSeconds(60));

		timeIs(START.plusSeconds(61));
		registry.closeExpired();

		verify(session).close(WebSocketSessionRegistry.TOKEN_EXPIRED);
		assertThat(WebSocketSessionRegistry.TOKEN_EXPIRED.getCode()).isEqualTo(4401);
	}

	@Test
	void doesNotCloseAnAuthenticatedSessionAfterTheAuthTimeoutAlone() throws IOException {
		WebSocketSession session = session("s1");
		timeIs(START);
		registry.register(session);
		registry.authenticated("s1", START.plusSeconds(3600));

		timeIs(START.plusSeconds(120));
		registry.closeExpired();

		verify(session, never()).close(CloseStatus.POLICY_VIOLATION);
	}

	@Test
	void ignoresAuthenticationOfAnUnknownSession() {
		registry.authenticated("unknown", START);

		registry.closeExpired();
	}

	@Test
	void doesNotCloseAnUnregisteredSession() throws IOException {
		WebSocketSession session = session("s1");
		timeIs(START);
		registry.register(session);
		registry.unregister("s1");

		timeIs(START.plusSeconds(120));
		registry.closeExpired();

		verify(session, never()).close(CloseStatus.POLICY_VIOLATION);
	}

	@Test
	void removesTheSessionEvenIfClosingFails() throws IOException {
		WebSocketSession session = session("s1");
		doThrow(new IOException("broken")).when(session).close(CloseStatus.POLICY_VIOLATION);
		timeIs(START);
		registry.register(session);

		timeIs(START.plusSeconds(11));
		registry.closeExpired();
		registry.closeExpired();

		verify(session).close(CloseStatus.POLICY_VIOLATION);
	}
}