package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceBusinessPartnerUseCase {

	DeviceBusinessPartners getDevicesOfBusinessPartner(Integer businessPartnerId);

	NamedIdRef setBuyerToAsGoodAsNew(Integer deviceId, UserDetails actor);

	void unsetBuyer(Integer deviceId, UserDetails actor);
}