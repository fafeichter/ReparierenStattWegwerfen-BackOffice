package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public abstract class AggregateRoot {

	private final List<Function<Integer, DomainEvent>> pendingEvents = new ArrayList<>();

	private Integer version;

	public abstract Integer getId();

	public Integer getVersion() {
		return version;
	}

	public void restoreVersion(Integer persistedVersion) {
		this.version = persistedVersion;
	}

	public List<DomainEvent> pullDomainEvents() {
		return pullDomainEvents(getId());
	}

	public List<DomainEvent> pullDomainEvents(Integer persistedId) {
		List<DomainEvent> events = pendingEvents.stream()
			.map(factory -> factory.apply(persistedId))
			.toList();
		pendingEvents.clear();
		return events;
	}

	protected void record(DomainEvent event) {
		pendingEvents.add(ignored -> event);
	}

	protected void recordLazily(Function<Integer, DomainEvent> factory) {
		pendingEvents.add(factory);
	}

	protected void recordAll(List<DomainEvent> events) {
		events.forEach(this::record);
	}
}