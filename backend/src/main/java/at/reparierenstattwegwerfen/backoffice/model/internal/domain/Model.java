package at.reparierenstattwegwerfen.backoffice.model.internal.domain;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
@Getter
@Builder(builderMethodName = "reconstitute")
public class Model implements NamedId {

	private final Integer id;
	private final String name;
	private final ModelSeries modelSeries;
	private final String modelNumber;
	private final String technicalSpecsUrl;
	private final Short releaseYear;
	private final Short releaseMonth;
	private final Short displaySize;
	private final BigDecimal displaySizeExact;

	public YearMonth getReleaseDate() {
		return YearMonth.of(releaseYear, releaseMonth);
	}
}