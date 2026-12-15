package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.BusinessPartnerAddressUseCase;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartner;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddress;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressChanged;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerNameChanged;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.extraction.BusinessPartnerAddressExtractionPort;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.extraction.BusinessPartnerAddressFromShippingLabel;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.SystemUser;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * @author Fabian Feichter
 * @since 10.07.2026
 */
@Service
@RequiredArgsConstructor
public class BusinessPartnerAddressService implements BusinessPartnerAddressUseCase {

	private final BusinessPartnerRepository businessPartnerRepository;
	private final BusinessPartnerAddressRepository addressRepository;
	private final BusinessPartnerAddressExtractionPort addressExtractionPort;
	private final TransactionTemplate transactionTemplate;
	private final ApplicationEventPublisher events;

	@Override
	public void extractAddressFromImage(Integer businessPartnerId, Resource shippingLabelImage) {
		BusinessPartnerAddressFromShippingLabel address = addressExtractionPort.extractAddress(shippingLabelImage);

		transactionTemplate.executeWithoutResult(_ -> {
			BusinessPartner businessPartner = businessPartnerRepository.getBusinessPartnerById(businessPartnerId);
			businessPartner.setFirstName(address.getFirstName());
			businessPartner.setLastName(address.getLastName());

			BusinessPartnerAddress businessPartnerAddress;
			if (businessPartner.getAddress() == null) {
				businessPartnerAddress = new BusinessPartnerAddress();
			} else {
				businessPartnerAddress = addressRepository.getBusinessPartnerAddressById(businessPartner.getAddress().getId());
			}

			businessPartnerAddress.setStreet(address.getStreet());
			businessPartnerAddress.setHouseNumber(address.getHouseNumber());
			businessPartnerAddress.setCity(address.getCity());
			businessPartnerAddress.setZipCode(address.getZipCode());
			businessPartnerAddress.setCountry(address.getCountry());

			BusinessPartnerAddress savedBusinessPartnerAddress = addressRepository.saveBusinessPartnerAddress(businessPartnerAddress);
			businessPartner.setAddress(savedBusinessPartnerAddress);
			businessPartnerRepository.saveBusinessPartner(businessPartner);

			BusinessPartnerNameChanged businessPartnerNameChangedEvent = BusinessPartnerNameChanged.builder()
				.source(this)
				.actor(SystemUser.get())
				.businessPartnerId(businessPartnerId)
				.firstName(address.getFirstName())
				.lastName(address.getLastName())
				.build();
			BusinessPartnerAddressChanged businessPartnerAddressChangedEvent = BusinessPartnerAddressChanged.builder()
				.source(this)
				.actor(SystemUser.get())
				.businessPartnerId(businessPartnerId)
				.businessPartnerAddressId(savedBusinessPartnerAddress.getId())
				.build();
			events.publishEvent(businessPartnerNameChangedEvent);
			events.publishEvent(businessPartnerAddressChangedEvent);
		});
	}
}