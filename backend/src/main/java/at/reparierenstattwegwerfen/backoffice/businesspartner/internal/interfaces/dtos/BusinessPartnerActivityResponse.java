package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Data
@Builder
public class BusinessPartnerActivityResponse {

	@NotEmpty
	private final String action;

	@NotEmpty
	private final String value;

	@NotEmpty
	private final String actor;

	@NotNull
	private Integer businessPartnerActivityId;

	@NotNull
	private LocalDateTime date;
}