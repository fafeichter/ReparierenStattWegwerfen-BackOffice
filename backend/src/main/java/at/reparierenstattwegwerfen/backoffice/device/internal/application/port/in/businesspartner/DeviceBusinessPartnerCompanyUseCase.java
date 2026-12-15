package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;


/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceBusinessPartnerCompanyUseCase {

	void createBusinessPartnerCompanyBuyerForDevice(Integer deviceId, CreateBusinessPartnerCompanyBuyerCommand command,
													Actor actor);
}