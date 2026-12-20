package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.config.MockAiModels;
import at.reparierenstattwegwerfen.backoffice.config.MockedOauth2ResourceServerConfig;
import at.reparierenstattwegwerfen.backoffice.config.TestcontainersConfiguration;
import at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent.FailedAsyncEvent;
import at.reparierenstattwegwerfen.backoffice.system.internal.testsupport.TestAsyncEvent;
import at.reparierenstattwegwerfen.backoffice.system.internal.testsupport.TestAsyncEventListener;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.modulith.events.EventPublication.Status;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@Import({
	TestcontainersConfiguration.class,
	MockedOauth2ResourceServerConfig.class
})
@SpringBootTest
@MockAiModels
@Transactional
class FailedAsyncEventRepositoryAdapterTests {

	private static final String EVENT_TYPE = TestAsyncEvent.class.getName();
	private static final String SERIALIZED_EVENT = "{\"value\":7}";
	private static final Instant OLDER_PUBLICATION_DATE = Instant.parse("2026-12-19T08:00:00Z");
	private static final Instant NEWER_PUBLICATION_DATE = Instant.parse("2026-12-20T08:00:00Z");
	private static final Instant NEWEST_PUBLICATION_DATE = Instant.parse("2026-12-20T09:00:00Z");
	private static final Instant LAST_RESUBMISSION_DATE = Instant.parse("2026-12-20T08:30:00Z");

	@Autowired
	private FailedAsyncEventRepositoryAdapter adapter;

	@Autowired
	private JdbcClient jdbcClient;

	@Test
	void findsOnlyAbandonedPublicationsTheMostRecentFirst() {
		UUID older = insertPublication(Status.ABANDONED, OLDER_PUBLICATION_DATE, null);
		UUID newer = insertPublication(Status.ABANDONED, NEWER_PUBLICATION_DATE, null);
		UUID failed = insertPublication(Status.FAILED, NEWEST_PUBLICATION_DATE, null);
		UUID resubmitted = insertPublication(Status.RESUBMITTED, NEWEST_PUBLICATION_DATE, null);
		UUID completed = insertPublication(Status.COMPLETED, NEWEST_PUBLICATION_DATE, null);
		Set<UUID> inserted = Set.of(older, newer, failed, resubmitted, completed);

		List<UUID> failedAsyncEventIds = adapter.findAll()
			.stream()
			.map(FailedAsyncEvent::getId)
			.filter(inserted::contains)
			.toList();

		assertThat(failedAsyncEventIds).containsExactly(newer, older);
	}

	@Test
	void readsAllColumns() {
		UUID id = insertPublication(Status.ABANDONED, NEWER_PUBLICATION_DATE, LAST_RESUBMISSION_DATE);

		FailedAsyncEvent failedAsyncEvent = adapter.findAll()
			.stream()
			.filter(candidate -> candidate.getId().equals(id))
			.findFirst()
			.orElseThrow();

		assertThat(failedAsyncEvent).isEqualTo(FailedAsyncEvent.builder()
			.id(id)
			.listenerId(TestAsyncEventListener.LISTENER_ID)
			.eventType(EVENT_TYPE)
			.serializedEvent(SERIALIZED_EVENT)
			.publicationDate(NEWER_PUBLICATION_DATE)
			.completionDate(null)
			.status(Status.ABANDONED.name())
			.completionAttempts(3)
			.lastResubmissionDate(LAST_RESUBMISSION_DATE)
			.build());
	}

	private UUID insertPublication(Status status, Instant publicationDate, Instant lastResubmissionDate) {
		UUID id = UUID.randomUUID();

		jdbcClient.sql("""
				INSERT INTO EVENT_PUBLICATION
					(ID, LISTENER_ID, EVENT_TYPE, SERIALIZED_EVENT, PUBLICATION_DATE, STATUS, COMPLETION_ATTEMPTS,
					LAST_RESUBMISSION_DATE)
				VALUES (:id, :listenerId, :eventType, :serializedEvent, :publicationDate, :status, :completionAttempts,
					:lastResubmissionDate)
				""")
			.param("id", id.toString())
			.param("listenerId", TestAsyncEventListener.LISTENER_ID)
			.param("eventType", EVENT_TYPE)
			.param("serializedEvent", SERIALIZED_EVENT)
			.param("publicationDate", Timestamp.from(publicationDate))
			.param("status", status.name())
			.param("completionAttempts", 3)
			.param("lastResubmissionDate", lastResubmissionDate == null ? null : Timestamp.from(lastResubmissionDate))
			.update();

		return id;
	}
}