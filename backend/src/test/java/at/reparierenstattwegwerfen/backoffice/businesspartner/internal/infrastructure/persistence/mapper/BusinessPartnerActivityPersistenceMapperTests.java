package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivity;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityType;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityTypeCode;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.entity.BusinessPartnerActivityEntity;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.entity.BusinessPartnerActivityTypeEntity;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class BusinessPartnerActivityPersistenceMapperTests {

	private final BusinessPartnerActivityPersistenceMapper mapper =
		new BusinessPartnerActivityPersistenceMapperImpl();
	private final BusinessPartnerActivityTypePersistenceMapper typeMapper =
		new BusinessPartnerActivityTypePersistenceMapperImpl();

	private static BusinessPartnerActivityTypeEntity typeEntity() {
		BusinessPartnerActivityTypeEntity type = new BusinessPartnerActivityTypeEntity();
		type.setId(2);
		type.setName("Name changed");
		type.setCode(BusinessPartnerActivityTypeCode.NAME_CHANGED);
		return type;
	}

	@Test
	void activityRoundTripKeepsEveryColumn() {
		BusinessPartnerActivityEntity entity = new BusinessPartnerActivityEntity();
		entity.setId(3);
		entity.setName("Name changed");
		entity.setActor("tester");
		entity.setBusinessPartnerId(5);
		entity.setActivityType(typeEntity());
		entity.setDate(LocalDateTime.of(2026, 12, 4, 14, 0));

		BusinessPartnerActivity activity = mapper.toDomain(entity);

		assertThat(activity.getBusinessPartnerId()).isEqualTo(BusinessPartnerId.of(5));
		assertThat(activity.getActivityType().getCode()).isEqualTo(BusinessPartnerActivityTypeCode.NAME_CHANGED);
		assertThat(mapper.toEntity(activity)).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(entity);
	}

	@Test
	void activityTypeRoundTripKeepsEveryColumn() {
		BusinessPartnerActivityTypeEntity entity = typeEntity();

		BusinessPartnerActivityType type = typeMapper.toDomain(entity);

		assertThat(type.getCode()).isEqualTo(BusinessPartnerActivityTypeCode.NAME_CHANGED);
		assertThat(typeMapper.toEntity(type)).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(entity);
	}

	@Test
	void businessPartnerIdConvertersAreNullSafe() {
		assertThat(mapper.toBusinessPartnerId(null)).isNull();
		assertThat(mapper.toBusinessPartnerId(4)).isEqualTo(BusinessPartnerId.of(4));
		assertThat(mapper.toInteger(null)).isNull();
		assertThat(mapper.toInteger(BusinessPartnerId.of(4))).isEqualTo(4);
		assertThat(mapper.toDomain(null)).isNull();
		assertThat(mapper.toEntity(null)).isNull();
	}
}