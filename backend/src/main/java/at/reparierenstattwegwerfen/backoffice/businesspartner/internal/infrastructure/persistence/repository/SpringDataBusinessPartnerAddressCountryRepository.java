package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.entity.BusinessPartnerAddressCountryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 10.07.2026
 */
public interface SpringDataBusinessPartnerAddressCountryRepository extends JpaRepository<BusinessPartnerAddressCountryEntity, Integer> {
	@Query("""
		from BusinessPartnerAddressCountryEntity c
		order by c.sortOrder
		""")
	List<BusinessPartnerAddressCountryEntity> findAllBusinessPartnerAddressCountries();

	BusinessPartnerAddressCountryEntity getByCode(String code);
}