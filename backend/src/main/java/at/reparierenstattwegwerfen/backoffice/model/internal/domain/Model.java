package at.reparierenstattwegwerfen.backoffice.model.internal.domain;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
@Getter
@Setter
public class Model implements NamedId {

	private Integer id;
	private String name;
	private ModelSeries modelSeries;
	private String modelNumber;
	private String technicalSpecsUrl;
	private Short releaseYear;
	private Short releaseMonth;
	private Short displaySize;
	private BigDecimal displaySizeExact;
}