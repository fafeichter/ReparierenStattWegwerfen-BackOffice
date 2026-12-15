package at.reparierenstattwegwerfen.backoffice.device.internal.application.buying;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerDetailsService;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.buying.DeviceBuyingDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.buying.DeviceBuyingDetailsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceBuyingDetailsService implements DeviceBuyingDetailsUseCase {

	private final DeviceRepository deviceRepository;
	private final BusinessPartnerDetailsService businessPartnerDetailsService;

	@Transactional(readOnly = true)
	@Override
	public DeviceBuyingDetails getDeviceBuyingDetails(Integer deviceId) {
		Device device = deviceRepository.getDeviceById(deviceId);

		return DeviceBuyingDetails.builder()
			.url(device.getUrl())
			.price(device.getPurchasePrice())
			.seller(businessPartnerDetailsService.getBusinessPartner(device.getSellerBusinessPartnerId()))
			.date(device.getBuyingDate())
			.build();
	}
}