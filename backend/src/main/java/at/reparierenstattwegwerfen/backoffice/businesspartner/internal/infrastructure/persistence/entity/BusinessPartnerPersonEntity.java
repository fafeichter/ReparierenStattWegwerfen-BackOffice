package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Fabian Feichter
 * @since 28.11.2026
 */
@Entity
@Table(name = "business_partner_person")
@DiscriminatorValue("PERSON")
@PrimaryKeyJoinColumn(name = "business_partner_id")
@Getter
@Setter
public class BusinessPartnerPersonEntity extends BusinessPartnerEntity {
}