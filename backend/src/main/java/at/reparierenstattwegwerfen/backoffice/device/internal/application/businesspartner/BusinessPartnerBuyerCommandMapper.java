package at.reparierenstattwegwerfen.backoffice.device.internal.application.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerCompanyCommand;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerPersonCommand;
import org.mapstruct.Mapper;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Mapper
public interface BusinessPartnerBuyerCommandMapper {

	CreateBusinessPartnerPersonCommand toPublishedCommand(CreateBusinessPartnerPersonBuyerCommand source);

	CreateBusinessPartnerCompanyCommand toPublishedCommand(CreateBusinessPartnerCompanyBuyerCommand source);
}