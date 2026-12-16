package at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class DeviceGradeTests {

	@Test
	void nameCombinesTierAndDescription() {
		DeviceGrade grade = DeviceGrade.reconstitute().id(2).tier("A").description("Like new").sortOrder(1).build();

		assertThat(grade.getName()).isEqualTo("A - Like new");
		assertThat(grade.getSortOrder()).isEqualTo(1);
	}
}