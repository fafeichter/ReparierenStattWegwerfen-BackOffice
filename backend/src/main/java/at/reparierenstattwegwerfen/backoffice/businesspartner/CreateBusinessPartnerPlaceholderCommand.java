package at.reparierenstattwegwerfen.backoffice.businesspartner;

import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 24.06.2026
 */
@Value
@Builder
public class CreateBusinessPartnerPlaceholderCommand {
	String firstName;
	String lastName;
}