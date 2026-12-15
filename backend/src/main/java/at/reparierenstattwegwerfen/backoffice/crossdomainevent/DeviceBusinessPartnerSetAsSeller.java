package at.reparierenstattwegwerfen.backoffice.crossdomainevent;

import lombok.Builder;
import lombok.Getter;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * @author Fabian Feichter
 * @since 21.09.2026
 */
@Getter
public class DeviceBusinessPartnerSetAsSeller extends PreciseTimestampedApplicationEvent {

	private final UserDetails actor;
	private final Integer deviceId;
	private final Integer sellerBusinessPartnerId;

	@Builder
	public DeviceBusinessPartnerSetAsSeller(Object source, UserDetails actor, Integer deviceId,
											Integer sellerBusinessPartnerId) {
		super(source);
		this.actor = actor;
		this.deviceId = deviceId;
		this.sellerBusinessPartnerId = sellerBusinessPartnerId;
	}
}