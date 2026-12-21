package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.*;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.entity.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class BusinessPartnerPersistenceMapperTests {

	private final BusinessPartnerPersistenceMapper mapper =
		new BusinessPartnerPersistenceMapper(new BusinessPartnerAddressPersistenceMapperImpl());

	private static BusinessPartnerAddressEntity addressEntity() {
		BusinessPartnerAddressCountryEntity country = new BusinessPartnerAddressCountryEntity();
		country.setId(1);
		country.setName("Austria");
		country.setCode("AT");
		country.setSortOrder(10);

		BusinessPartnerAddressEntity address = new BusinessPartnerAddressEntity();
		address.setId(8);
		address.setStreet("Hauptstrasse");
		address.setHouseNumber("1");
		address.setZipCode("1010");
		address.setCity("Wien");
		address.setCountry(country);
		return address;
	}

	private static BusinessPartnerPersonEntity personEntity() {
		BusinessPartnerPersonEntity entity = new BusinessPartnerPersonEntity();
		entity.setId(5);
		entity.setVersion(4);
		entity.setFirstName("Erika");
		entity.setLastName("Musterfrau");
		entity.setTelephone("+43 664 1234567");
		entity.setEmail("erika@example.at");
		entity.setScammer(true);
		entity.setAddress(addressEntity());
		return entity;
	}

	private static BusinessPartnerCompanyEntity companyEntity() {
		BusinessPartnerCompanyEntity entity = new BusinessPartnerCompanyEntity();
		entity.setId(6);
		entity.setVersion(1);
		entity.setName("ACME");
		entity.setUid("ATU12345678");
		entity.setFirstName("Max");
		entity.setLastName("Mustermann");
		entity.setTelephone("0664/1234567");
		entity.setEmail("office@acme.at");
		entity.setScammer(false);
		entity.setAddress(addressEntity());
		return entity;
	}

	@Test
	void mapsAPersonEntityIntoAPerson() {
		BusinessPartner partner = mapper.toDomain(personEntity());

		assertThat(partner).isInstanceOf(BusinessPartnerPerson.class);
		assertThat(partner.getId()).isEqualTo(5);
		assertThat(partner.getVersion()).isEqualTo(4);
		assertThat(partner.getName()).isEqualTo("Erika Musterfrau");
		assertThat(partner.getTelephone()).isEqualTo(PhoneNumber.of("+43 664 1234567"));
		assertThat(partner.getEmail()).isEqualTo(EmailAddress.of("erika@example.at"));
		assertThat(partner.isScammer()).isTrue();
		assertThat(partner.getAddress().getCity()).isEqualTo("Wien");
		assertThat(partner.getAddress().getCountry().getCode()).isEqualTo("AT");
	}

	@Test
	void mapsACompanyEntityIntoACompany() {
		BusinessPartner partner = mapper.toDomain(companyEntity());

		assertThat(partner).isInstanceOf(BusinessPartnerCompany.class);
		BusinessPartnerCompany company = (BusinessPartnerCompany) partner;
		assertThat(company.getName()).isEqualTo("ACME");
		assertThat(company.getUid()).isEqualTo("ATU12345678");
		assertThat(company.getFirstName()).isEqualTo("Max");
		assertThat(company.getLastName()).isEqualTo("Mustermann");
		assertThat(company.isScammer()).isFalse();
	}

	@Test
	void personRoundTripKeepsEveryColumn() {
		BusinessPartnerPersonEntity entity = personEntity();

		BusinessPartnerEntity mappedBack = mapper.toEntity(mapper.toDomain(entity));

		assertThat(mappedBack).isInstanceOf(BusinessPartnerPersonEntity.class);
		assertThat(mappedBack).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(entity);
	}

	@Test
	void companyRoundTripKeepsEveryColumn() {
		BusinessPartnerCompanyEntity entity = companyEntity();

		BusinessPartnerEntity mappedBack = mapper.toEntity(mapper.toDomain(entity));

		assertThat(mappedBack).isInstanceOf(BusinessPartnerCompanyEntity.class);
		assertThat(mappedBack).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(entity);
	}

	@Test
	void missingOptionalColumnsStayMissingAndMissingScammerFlagMeansFalse() {
		BusinessPartnerPersonEntity entity = new BusinessPartnerPersonEntity();
		entity.setId(7);
		entity.setFirstName("Erika");
		entity.setLastName("Musterfrau");
		entity.setTelephone(" ");

		BusinessPartner partner = mapper.toDomain(entity);

		assertThat(partner.getTelephone()).isNull();
		assertThat(partner.getEmail()).isNull();
		assertThat(partner.getAddress()).isNull();
		assertThat(partner.isScammer()).isFalse();
		BusinessPartnerEntity mappedBack = mapper.toEntity(partner);
		assertThat(mappedBack.getTelephone()).isNull();
		assertThat(mappedBack.getEmail()).isNull();
		assertThat(mappedBack.getAddress()).isNull();
		assertThat(mappedBack.getScammer()).isFalse();
	}

	@Test
	void unsupportedEntityTypesAreRejected() {
		BusinessPartnerEntity unsupported = new BusinessPartnerEntity() {
		};

		assertThatThrownBy(() -> mapper.toDomain(unsupported)).isInstanceOf(IllegalArgumentException.class);
	}
}