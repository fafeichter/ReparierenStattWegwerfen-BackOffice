package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class NamedIdRefTests {

	@Test
	void fromNullReturnsNull() {
		assertThat(NamedIdRef.from(null)).isNull();
	}

	@Test
	void fromCopiesIdAndName() {
		NamedId source = new NamedId() {
			@Override
			public Integer getId() {
				return 4;
			}

			@Override
			public String getName() {
				return "Display";
			}
		};

		NamedIdRef ref = NamedIdRef.from(source);

		assertThat(ref.getId()).isEqualTo(4);
		assertThat(ref.getName()).isEqualTo("Display");
		assertThat(ref).isEqualTo(new NamedIdRef(4, "Display"));
	}
}