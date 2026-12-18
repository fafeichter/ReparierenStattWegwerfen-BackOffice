package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class AggregateRootTests {

	@Test
	void pullingReturnsRecordedEventsInOrderAndClearsThem() {
		TestAggregate aggregate = new TestAggregate(1);
		TestEvent first = new TestEvent(10);
		TestEvent second = new TestEvent(20);
		aggregate.recordEagerly(first);
		aggregate.recordEagerly(second);

		assertThat(aggregate.pullDomainEvents()).containsExactly(first, second);
		assertThat(aggregate.pullDomainEvents()).isEmpty();
	}

	@Test
	void lazyEventsReceiveThePersistedIdPassedWhenPulling() {
		TestAggregate aggregate = new TestAggregate(null);
		aggregate.recordLazilyWithId();

		assertThat(aggregate.pullDomainEvents(99))
			.singleElement()
			.isInstanceOfSatisfying(TestEvent.class, event -> assertThat(event.getSourceId()).isEqualTo(99));
	}

	@Test
	void pullingWithoutArgumentUsesTheAggregateId() {
		TestAggregate aggregate = new TestAggregate(5);
		aggregate.recordLazilyWithId();

		assertThat(aggregate.pullDomainEvents())
			.singleElement()
			.isInstanceOfSatisfying(TestEvent.class, event -> assertThat(event.getSourceId()).isEqualTo(5));
	}

	@Test
	void eagerEventsAreNotAffectedByThePersistedId() {
		TestAggregate aggregate = new TestAggregate(1);
		TestEvent event = new TestEvent(7);
		aggregate.recordEagerly(event);

		assertThat(aggregate.pullDomainEvents(99)).containsExactly(event);
	}

	@Test
	void eagerAndLazyEventsKeepTheirRecordingOrder() {
		TestAggregate aggregate = new TestAggregate(1);
		TestEvent eager = new TestEvent(7);
		aggregate.recordEagerly(eager);
		aggregate.recordLazilyWithId();

		List<DomainEvent> events = aggregate.pullDomainEvents(50);

		assertThat(events).hasSize(2);
		assertThat(events.get(0)).isSameAs(eager);
		assertThat(((TestEvent) events.get(1)).getSourceId()).isEqualTo(50);
	}

	@Test
	void recordAllAddsEveryEventInOrder() {
		TestAggregate aggregate = new TestAggregate(1);
		TestEvent first = new TestEvent(1);
		TestEvent second = new TestEvent(2);

		aggregate.recordEvents(List.of(first, second));

		assertThat(aggregate.pullDomainEvents()).containsExactly(first, second);
	}

	@Test
	void versionIsUnknownUntilRestored() {
		TestAggregate aggregate = new TestAggregate(1);

		assertThat(aggregate.getVersion()).isNull();

		aggregate.restoreVersion(3);

		assertThat(aggregate.getVersion()).isEqualTo(3);
	}

	private static final class TestEvent extends DomainEvent {

		private final Integer sourceId;

		TestEvent(Integer sourceId) {
			this.sourceId = sourceId;
		}

		Integer getSourceId() {
			return sourceId;
		}
	}

	private static final class TestAggregate extends AggregateRoot {

		private final Integer id;

		TestAggregate(Integer id) {
			this.id = id;
		}

		@Override
		public Integer getId() {
			return id;
		}

		void recordEagerly(DomainEvent event) {
			record(event);
		}

		void recordLazilyWithId() {
			recordLazily(TestEvent::new);
		}

		void recordEvents(List<DomainEvent> events) {
			recordAll(events);
		}
	}
}