package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent.FailedAsyncEvent;
import at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent.FailedAsyncEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.modulith.events.EventPublication.Status;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@Component
@RequiredArgsConstructor
public class FailedAsyncEventRepositoryAdapter implements FailedAsyncEventRepository {

	private final JdbcClient jdbcClient;

	private static FailedAsyncEvent toFailedAsyncEvent(ResultSet resultSet, int rowNumber) throws SQLException {
		return FailedAsyncEvent.builder()
			.id(UUID.fromString(resultSet.getString("ID")))
			.listenerId(resultSet.getString("LISTENER_ID"))
			.eventType(resultSet.getString("EVENT_TYPE"))
			.serializedEvent(resultSet.getString("SERIALIZED_EVENT"))
			.publicationDate(toInstant(resultSet.getTimestamp("PUBLICATION_DATE")))
			.completionDate(toInstant(resultSet.getTimestamp("COMPLETION_DATE")))
			.status(resultSet.getString("STATUS"))
			.completionAttempts(resultSet.getInt("COMPLETION_ATTEMPTS"))
			.lastResubmissionDate(toInstant(resultSet.getTimestamp("LAST_RESUBMISSION_DATE")))
			.build();
	}

	private static Instant toInstant(Timestamp timestamp) {
		return timestamp == null ? null : timestamp.toInstant();
	}

	@Override
	public List<FailedAsyncEvent> findAll() {
		return jdbcClient.sql("""
				SELECT ID, LISTENER_ID, EVENT_TYPE, SERIALIZED_EVENT, PUBLICATION_DATE, COMPLETION_DATE,
					STATUS, COMPLETION_ATTEMPTS, LAST_RESUBMISSION_DATE
				FROM EVENT_PUBLICATION
				WHERE STATUS = :status
				ORDER BY PUBLICATION_DATE DESC, ID
				""")
			.param("status", Status.ABANDONED.name())
			.query(FailedAsyncEventRepositoryAdapter::toFailedAsyncEvent)
			.list();
	}
}