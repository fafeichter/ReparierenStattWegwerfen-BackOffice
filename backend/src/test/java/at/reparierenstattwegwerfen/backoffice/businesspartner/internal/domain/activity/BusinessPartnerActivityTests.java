package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityTypeCode.MARKED_AS_SCAMMER;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class BusinessPartnerActivityTests {

	@Test
	void recordCopiesAllValuesAndUsesUsernameAsActor() {
		LocalDateTime date = LocalDateTime.of(2026, 12, 15, 10, 0);
		BusinessPartnerActivityType type = BusinessPartnerActivityType.builder().id(6).code(MARKED_AS_SCAMMER).name("Scammer").build();

		BusinessPartnerActivity activity = BusinessPartnerActivity.record(date, Actor.of("tester"), new BusinessPartnerId(3), type, "Max");

		assertThat(activity.getId()).isNull();
		assertThat(activity.getDate()).isEqualTo(date);
		assertThat(activity.getActor()).isEqualTo("tester");
		assertThat(activity.getBusinessPartnerId()).isEqualTo(new BusinessPartnerId(3));
		assertThat(activity.getActivityType()).isEqualTo(type);
		assertThat(activity.getName()).isEqualTo("Max");
	}
}