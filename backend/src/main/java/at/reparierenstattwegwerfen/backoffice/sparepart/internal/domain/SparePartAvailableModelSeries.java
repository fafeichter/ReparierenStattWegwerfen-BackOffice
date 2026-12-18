package at.reparierenstattwegwerfen.backoffice.sparepart.internal.domain;

import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Getter
@Builder(builderMethodName = "reconstitute")
public class SparePartAvailableModelSeries {

	private final Integer id;
	private final SparePart sparePart;
	private final Integer modelSeriesId;
}