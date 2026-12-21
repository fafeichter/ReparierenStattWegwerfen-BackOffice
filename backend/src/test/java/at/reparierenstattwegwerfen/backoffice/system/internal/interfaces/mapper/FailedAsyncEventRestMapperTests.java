package at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.asyncevent.FailedAsyncEventDetails;
import at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent.AsyncEventFailed;
import at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.dtos.FailedAsyncEventResponse;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class FailedAsyncEventRestMapperTests {

	private static final Instant PUBLISHED = Instant.parse("2026-12-07T10:15:30Z");
	private static final LocalDateTime PUBLISHED_LOCAL = LocalDateTime.ofInstant(PUBLISHED, ZoneId.systemDefault());

	private final FailedAsyncEventRestMapper mapper = new FailedAsyncEventRestMapperImpl();

	@Test
	void mapsDetailsAndRenamesTheEventTypeToEventClassType() {
		UUID id = UUID.randomUUID();
		FailedAsyncEventDetails details = FailedAsyncEventDetails.builder()
			.id(id)
			.eventType("com.example.SomeEvent")
			.publicationDate(PUBLISHED)
			.build();

		FailedAsyncEventResponse response = mapper.toResponse(details);

		assertThat(response.getId()).isEqualTo(id);
		assertThat(response.getEventClassType()).isEqualTo("com.example.SomeEvent");
		assertThat(response.getPublicationDate()).isEqualTo(PUBLISHED_LOCAL);
	}

	@Test
	void mapsAFailedEventTheSameWay() {
		UUID id = UUID.randomUUID();
		AsyncEventFailed event = AsyncEventFailed.builder()
			.id(id)
			.eventType("com.example.OtherEvent")
			.publicationDate(PUBLISHED)
			.build();

		FailedAsyncEventResponse response = mapper.toResponse(event);

		assertThat(response.getId()).isEqualTo(id);
		assertThat(response.getEventClassType()).isEqualTo("com.example.OtherEvent");
		assertThat(response.getPublicationDate()).isEqualTo(PUBLISHED_LOCAL);
	}

	@Test
	void mapsEveryDetailOfAList() {
		List<FailedAsyncEventDetails> details = List.of(
			FailedAsyncEventDetails.builder().id(UUID.randomUUID()).eventType("A").publicationDate(PUBLISHED).build(),
			FailedAsyncEventDetails.builder().id(UUID.randomUUID()).eventType("B").publicationDate(PUBLISHED).build());

		assertThat(mapper.toResponses(details)).extracting(FailedAsyncEventResponse::getEventClassType)
			.containsExactly("A", "B");
	}

	@Test
	void missingInstantIsMappedToNull() {
		assertThat(mapper.toLocalDateTime(null)).isNull();
		assertThat(mapper.toLocalDateTime(PUBLISHED)).isEqualTo(PUBLISHED_LOCAL);
	}
}