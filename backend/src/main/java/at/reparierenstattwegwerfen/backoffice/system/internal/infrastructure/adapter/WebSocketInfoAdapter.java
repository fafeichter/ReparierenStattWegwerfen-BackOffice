package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.adapter;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.info.SystemInfoDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.user.SimpSession;
import org.springframework.messaging.simp.user.SimpSubscription;
import org.springframework.messaging.simp.user.SimpUser;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.config.WebSocketMessageBrokerStats;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@Component
@RequiredArgsConstructor
public class WebSocketInfoAdapter {

	private final WebSocketMessageBrokerStats webSocketStats;
	private final SimpUserRegistry webSocketRegistry;

	SystemInfoDetails.WebSocketInfo getWebSocketInfo() {
		SystemInfoDetails.StompInfo stompInfo = SystemInfoDetails.StompInfo.builder()
			.activeSessions(Objects.requireNonNull(webSocketStats.getWebSocketSessionStats()).getWebSocketSessions())
			.userSessions(getUserSessions())
			.subscribedTopics(getSubscribedTopics())
			.build();

		return SystemInfoDetails.WebSocketInfo.builder().stomp(stompInfo).build();
	}

	private Map<String, Long> getSubscribedTopics() {
		return webSocketRegistry.getUsers()
			.stream()
			.flatMap(user -> user.getSessions().stream())
			.flatMap(session -> session.getSubscriptions().stream())
			.collect(Collectors.groupingBy(
				SimpSubscription::getDestination,
				TreeMap::new,
				Collectors.counting()));
	}

	private Map<String, List<String>> getUserSessions() {
		return webSocketRegistry.getUsers()
			.stream()
			.collect(Collectors.toMap(
				SimpUser::getName,
				user -> user.getSessions().stream()
					.map(SimpSession::getId)
					.collect(Collectors.toList()),
				(user1, user2) -> user1,
				TreeMap::new));
	}
}