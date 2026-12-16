package at.reparierenstattwegwerfen.backoffice.device.internal.application.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceBusinessPartnerUseCase {

	DeviceBusinessPartnersDetails getDevicesOfBusinessPartner(Integer businessPartnerId);

	NamedIdRef setBuyerToAsGoodAsNew(Integer deviceId, Actor actor);

	void unsetBuyer(Integer deviceId, Actor actor);
}