package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class ModelItemIdsMapperTests {

	@Test
	void groupsRowsByModelKeepingOrderAndRemovingDuplicates() {
		List<Object[]> rows = List.of(
			new Object[]{1, 30},
			new Object[]{2, 10},
			new Object[]{1, 20},
			new Object[]{1, 30},
			new Object[]{2L, 11});

		assertThat(ModelItemIdsMapper.groupByModel(rows))
			.containsEntry(1, List.of(30, 20))
			.containsEntry(2, List.of(10, 11))
			.hasSize(2);
	}

	@Test
	void noRowsMeansNoModels() {
		assertThat(ModelItemIdsMapper.groupByModel(List.of())).isEmpty();
	}
}
