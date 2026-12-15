package at.reparierenstattwegwerfen.backoffice.device.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerCreationService;
import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerDetailsService;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBusinessPartnerSetAsBuyer;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBusinessPartnerUnsetAsBuyer;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceBusinesspartnerDto;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdDto;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 10.07.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceBusinessPartnerService {

	private final DeviceRepository deviceRepository;
	private final BusinessPartnerCreationService businessPartnerService;
	private final ApplicationEventPublisher events;
	private final BusinessPartnerDetailsService businessPartnerDetailsService;

	@Transactional(readOnly = true)
	public DeviceBusinesspartnerDto getDevicesOfBusinessPartner(Integer businessPartnerId) {
		List<NamedIdDto> soldDevices = deviceRepository.getDeviceBySellerBusinessPartnerId(businessPartnerId)
			.stream()
			.map(NamedIdDto::from)
			.toList();
		List<NamedIdDto> boughtDevices = deviceRepository.getByBuyerBusinessPartnerId(businessPartnerId)
			.stream()
			.map(NamedIdDto::from)
			.toList();

		return DeviceBusinesspartnerDto.builder()
			.soldDevices(soldDevices)
			.boughtDevices(boughtDevices)
			.build();
	}

	@Transactional
	public NamedIdDto setBuyerToAsGoodAsNew(Integer deviceId, UserDetails actor) {
		Device device = deviceRepository.getDeviceById(deviceId);
		int asgoodasnewBusinessPartnerId = businessPartnerService.getAsGoodAsNewBusinessPartnerId();
		device.setBuyerBusinessPartnerId(asgoodasnewBusinessPartnerId);
		deviceRepository.saveDevice(device);

		DeviceBusinessPartnerSetAsBuyer businessPartnerSetAsBuyerEvent = DeviceBusinessPartnerSetAsBuyer.builder()
			.source(this)
			.actor(actor)
			.buyerBusinessPartnerId(asgoodasnewBusinessPartnerId)
			.deviceId(deviceId)
			.build();
		events.publishEvent(businessPartnerSetAsBuyerEvent);

		return businessPartnerDetailsService.getBusinessPartner(asgoodasnewBusinessPartnerId);
	}

	@Transactional
	public void unsetBuyer(Integer deviceId, UserDetails actor) {
		Device device = deviceRepository.getDeviceById(deviceId);
		Integer oldBuyerBusinessPartnerId = device.getBuyerBusinessPartnerId();
		device.setBuyerBusinessPartnerId(null);
		deviceRepository.saveDevice(device);

		DeviceBusinessPartnerUnsetAsBuyer businessPartnerUnsetAsBuyer = DeviceBusinessPartnerUnsetAsBuyer.builder()
			.source(this)
			.actor(actor)
			.oldBuyerBusinessPartnerId(oldBuyerBusinessPartnerId)
			.deviceId(deviceId)
			.build();
		events.publishEvent(businessPartnerUnsetAsBuyer);
	}
}