package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.entity.BusinessPartnerAddressEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * @author Fabian Feichter
 * @since 10.07.2026
 */
public interface SpringDataBusinessPartnerAddressRepository extends JpaRepository<BusinessPartnerAddressEntity, Integer> {

	@Query("""
		select a
		from BusinessPartnerEntity bp
		join bp.address a
		left join fetch a.country
		where bp.id = :businessPartnerId
		""")
	BusinessPartnerAddressEntity getAddressOfBusinessPartner(Integer businessPartnerId);
}