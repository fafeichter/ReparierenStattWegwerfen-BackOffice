package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Basis-Entity für alle Business Partner (Class Table Inheritance / JOINED).
 * Gemeinsame Daten liegen in {@code business_partner}, typspezifische Daten in
 * {@code business_partner_person} bzw. {@code business_partner_company}.
 *
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Entity
@Table(name = "business_partner")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "business_partner_type", discriminatorType = DiscriminatorType.STRING, length = 16)
@Getter
@Setter
public abstract class BusinessPartnerEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "business_partner_id")
	private Integer id;

	@Column(name = "first_name")
	private String firstName;

	@Column(name = "last_name")
	private String lastName;

	@Column(name = "telephone")
	private String telephone;

	@Column(name = "email")
	private String email;

	@Column(name = "scammer")
	private Boolean scammer;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "business_partner_address_id")
	private BusinessPartnerAddressEntity address;
}