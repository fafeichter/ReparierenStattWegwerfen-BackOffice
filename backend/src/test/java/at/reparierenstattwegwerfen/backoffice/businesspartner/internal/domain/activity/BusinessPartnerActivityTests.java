package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class BusinessPartnerActivityTests {

	@Test
	void recordCopiesAllValuesAndUsesUsernameAsActor() {
		LocalDateTime date = LocalDateTime.of(2026, 12, 15, 10, 0);
		BusinessPartnerActivityType type = BusinessPartnerActivityType.builder().id(6).name("Scammer").build();

		BusinessPartnerActivity activity = BusinessPartnerActivity.record(date, Actor.of("tester"), 3, type, "Max");

		assertThat(activity.getId()).isNull();
		assertThat(activity.getDate()).isEqualTo(date);
		assertThat(activity.getActor()).isEqualTo("tester");
		assertThat(activity.getBusinessPartnerId()).isEqualTo(3);
		assertThat(activity.getActivityType()).isEqualTo(type);
		assertThat(activity.getName()).isEqualTo("Max");
	}

	@Test
	void activityTypeIdsMatchDatabaseMasterData() {
		assertThat(BusinessPartnerActivityType.ID_CREATED).isEqualTo(1);
		assertThat(BusinessPartnerActivityType.ID_NAME_CHANGED).isEqualTo(2);
		assertThat(BusinessPartnerActivityType.ID_ADDRESS_CHANGED).isEqualTo(3);
		assertThat(BusinessPartnerActivityType.ID_ASSIGNED_AS_SELLER).isEqualTo(4);
		assertThat(BusinessPartnerActivityType.ID_ASSIGNED_AS_BUYER).isEqualTo(5);
		assertThat(BusinessPartnerActivityType.ID_MARKED_AS_SCAMMER).isEqualTo(6);
		assertThat(BusinessPartnerActivityType.ID_UNMARKED_AS_SCAMMER).isEqualTo(7);
		assertThat(BusinessPartnerActivityType.ID_REMOVED_AS_BUYER).isEqualTo(8);
	}
}