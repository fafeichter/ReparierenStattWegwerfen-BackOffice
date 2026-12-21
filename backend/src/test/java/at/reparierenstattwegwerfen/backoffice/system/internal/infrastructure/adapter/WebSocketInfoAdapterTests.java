package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.adapter;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.info.SystemInfoDetails;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.user.SimpSession;
import org.springframework.messaging.simp.user.SimpSubscription;
import org.springframework.messaging.simp.user.SimpUser;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.web.socket.config.WebSocketMessageBrokerStats;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class WebSocketInfoAdapterTests {

	private final WebSocketMessageBrokerStats stats = mock(WebSocketMessageBrokerStats.class, RETURNS_DEEP_STUBS);
	private final SimpUserRegistry registry = mock(SimpUserRegistry.class);
	private final WebSocketInfoAdapter adapter = new WebSocketInfoAdapter(stats, registry);

	private static SimpSubscription subscription(String destination) {
		SimpSubscription subscription = mock(SimpSubscription.class);
		when(subscription.getDestination()).thenReturn(destination);
		return subscription;
	}

	private static SimpSession session(String sessionId, String... destinations) {
		SimpSession session = mock(SimpSession.class);
		when(session.getId()).thenReturn(sessionId);
		Set<SimpSubscription> subscriptions = new LinkedHashSet<>();
		for (String destination : destinations) {
			subscriptions.add(subscription(destination));
		}
		when(session.getSubscriptions()).thenReturn(subscriptions);
		return session;
	}

	private static SimpUser user(String name, SimpSession... sessions) {
		SimpUser user = mock(SimpUser.class);
		when(user.getName()).thenReturn(name);
		when(user.getSessions()).thenReturn(Set.of(sessions));
		return user;
	}

	@Test
	void reportsSessionsPerUserAndSubscriptionsPerTopic() {
		when(stats.getWebSocketSessionStats().getWebSocketSessions()).thenReturn(3);
		SimpUser bob = user("bob", session("s2", "/topic/a"));
		SimpUser alice = user("alice", session("s1", "/topic/a", "/topic/b"));
		when(registry.getUsers()).thenReturn(Set.of(bob, alice));

		SystemInfoDetails.StompInfo info = adapter.getWebSocketInfo().getStomp();

		assertThat(info.getActiveSessions()).isEqualTo(3);
		assertThat(info.getUserSessions()).containsOnlyKeys("alice", "bob");
		assertThat(info.getUserSessions().get("alice")).containsExactly("s1");
		assertThat(info.getUserSessions().get("bob")).containsExactly("s2");
		assertThat(info.getSubscribedTopics()).containsExactly(
			Map.entry("/topic/a", 2L), Map.entry("/topic/b", 1L));
	}

	@Test
	void reportsEmptyMapsWithoutUsers() {
		when(stats.getWebSocketSessionStats().getWebSocketSessions()).thenReturn(0);
		when(registry.getUsers()).thenReturn(Set.of());

		SystemInfoDetails.StompInfo info = adapter.getWebSocketInfo().getStomp();

		assertThat(info.getActiveSessions()).isZero();
		assertThat(info.getUserSessions()).isEmpty();
		assertThat(info.getSubscribedTopics()).isEmpty();
	}
}