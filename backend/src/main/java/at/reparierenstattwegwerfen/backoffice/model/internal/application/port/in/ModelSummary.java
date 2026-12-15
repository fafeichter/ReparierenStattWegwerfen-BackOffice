package at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in;

import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class ModelSummary {
	Integer id;
	String name;
	String modelNumber;
	Short releaseYear;
	Short releaseMonth;
}