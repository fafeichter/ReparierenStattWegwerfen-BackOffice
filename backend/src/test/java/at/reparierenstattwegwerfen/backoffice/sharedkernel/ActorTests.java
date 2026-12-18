package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class ActorTests {

	@Test
	void systemActorIsMarkedAsSystem() {
		assertThat(Actor.system().isSystem()).isTrue();
		assertThat(Actor.system().getUsername()).isEqualTo("system");
	}

	@Test
	void userActorIsNotSystem() {
		Actor actor = Actor.of("jane");

		assertThat(actor.isSystem()).isFalse();
		assertThat(actor).isEqualTo(Actor.of("jane"));
	}

	@Test
	void domainEventRecordsOccurrenceTime() {
		DomainEvent event = new DomainEvent() {
		};

		assertThat(event.getOccurredAt()).isNotNull();
	}
}