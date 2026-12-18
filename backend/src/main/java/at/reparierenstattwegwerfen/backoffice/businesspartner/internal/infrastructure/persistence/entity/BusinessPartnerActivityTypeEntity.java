package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.entity;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityTypeCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Entity
@Table(name = "business_partner_activity_type")
@Getter
@Setter
public class BusinessPartnerActivityTypeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "business_partner_activity_type_id")
	private Integer id;

	@Column(name = "name")
	private String name;

	@Enumerated(EnumType.STRING)
	@Column(name = "code")
	private BusinessPartnerActivityTypeCode code;
}