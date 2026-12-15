package at.reparierenstattwegwerfen.backoffice.device.internal.application.buying;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerLookupApi;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.buying.DeviceBuyingView;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.buying.DeviceBuyingDetailsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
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
	private final BusinessPartnerLookupApi businessPartnerLookupApi;

	@Transactional(readOnly = true)
	@Override
	public DeviceBuyingView getDeviceBuyingDetails(Integer deviceId) {
		Device device = deviceRepository.getById(deviceId);

		return DeviceBuyingView.builder()
			.url(device.getUrl())
			.price(Money.toDouble(device.getPurchasePrice()))
			.seller(businessPartnerLookupApi.getBusinessPartner(device.getSellerBusinessPartnerId()))
			.date(device.getBuyingDate())
			.build();
	}
}