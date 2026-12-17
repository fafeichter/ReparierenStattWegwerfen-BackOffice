package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
public final class ModelItemIdsMapper {

	private ModelItemIdsMapper() {
	}

	public static Map<Integer, List<Integer>> groupByModel(Collection<Object[]> rows) {
		Map<Integer, Set<Integer>> idsByModel = new LinkedHashMap<>();
		for (Object[] row : rows) {
			Integer modelId = ((Number) row[0]).intValue();
			Integer itemId = ((Number) row[1]).intValue();
			idsByModel.computeIfAbsent(modelId, _ -> new LinkedHashSet<>()).add(itemId);
		}

		Map<Integer, List<Integer>> result = new LinkedHashMap<>();
		idsByModel.forEach((modelId, itemIds) -> result.put(modelId, List.copyOf(itemIds)));
		return result;
	}
}
