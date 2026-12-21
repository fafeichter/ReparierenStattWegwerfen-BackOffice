package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountry;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerAddress;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.entity.BusinessPartnerAddressCountryEntity;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.entity.BusinessPartnerAddressEntity;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class BusinessPartnerAddressPersistenceMapperTests {

	private final BusinessPartnerAddressPersistenceMapper addressMapper =
		new BusinessPartnerAddressPersistenceMapperImpl();
	private final BusinessPartnerAddressCountryPersistenceMapper countryMapper =
		new BusinessPartnerAddressCountryPersistenceMapperImpl();

	@Test
	void addressRoundTripKeepsEveryColumnIncludingTheCountry() {
		BusinessPartnerAddressCountryEntity country = new BusinessPartnerAddressCountryEntity();
		country.setId(1);
		country.setName("Austria");
		country.setCode("AT");
		country.setSortOrder(10);
		BusinessPartnerAddressEntity entity = new BusinessPartnerAddressEntity();
		entity.setId(8);
		entity.setStreet("Hauptstrasse");
		entity.setHouseNumber("1");
		entity.setZipCode("1010");
		entity.setCity("Wien");
		entity.setCountry(country);

		BusinessPartnerAddress address = addressMapper.toDomain(entity);

		assertThat(address.getStreet()).isEqualTo("Hauptstrasse");
		assertThat(address.getCountry().getName()).isEqualTo("Austria");
		assertThat(addressMapper.toEntity(address)).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(entity);
	}

	@Test
	void countryRoundTripKeepsEveryColumn() {
		BusinessPartnerAddressCountryEntity entity = new BusinessPartnerAddressCountryEntity();
		entity.setId(2);
		entity.setName("Germany");
		entity.setCode("DE");
		entity.setSortOrder(20);

		BusinessPartnerAddressCountry country = countryMapper.toDomain(entity);

		assertThat(country.getSortOrder()).isEqualTo(20);
		assertThat(countryMapper.toEntity(country)).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(entity);
	}

	@Test
	void nullsAreMappedToNull() {
		assertThat(addressMapper.toDomain(null)).isNull();
		assertThat(addressMapper.toEntity(null)).isNull();
		assertThat(countryMapper.toDomain(null)).isNull();
		assertThat(countryMapper.toEntity(null)).isNull();
	}
}