package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class ModelIdTests {

	@Test
	void acceptsPositiveValues() {
		assertThat(ModelId.of(1).value()).isEqualTo(1);
		assertThat(ModelId.of(42)).isEqualTo(new ModelId(42));
	}

	@Test
	void rejectsValuesBelowOne() {
		assertThatThrownBy(() -> new ModelId(0))
			.isInstanceOf(DomainValidationException.class)
			.hasMessageContaining("must be greater or equal than 1");
		assertThatThrownBy(() -> new ModelId(-5)).isInstanceOf(DomainValidationException.class);
	}

	@Test
	void rejectsMissingValues() {
		assertThatThrownBy(() -> ModelId.of(null)).isInstanceOf(NullPointerException.class);
	}

	@Test
	void convertsNullableValues() {
		assertThat(ModelId.ofNullable(null)).isNull();
		assertThat(ModelId.ofNullable(7)).isEqualTo(ModelId.of(7));
		assertThat(ModelId.valueOrNull(null)).isNull();
		assertThat(ModelId.valueOrNull(ModelId.of(7))).isEqualTo(7);
	}

	@Test
	void printsTheNumber() {
		assertThat(ModelId.of(12)).hasToString("12");
	}
}