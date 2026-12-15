package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Fabian Feichter
 * @since 28.11.2026
 */
@Entity
@Table(name = "business_partner_company")
@DiscriminatorValue("COMPANY")
@PrimaryKeyJoinColumn(name = "business_partner_id")
@Getter
@Setter
public class BusinessPartnerCompanyEntity extends BusinessPartnerEntity {

	@Column(name = "name", nullable = false)
	private String name;

	@Column(name = "uid", unique = true)
	private String uid;
}