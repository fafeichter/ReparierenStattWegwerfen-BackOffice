package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.BusinessPartnerActivityDetails;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.BusinessPartnerActivityUseCase;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartner;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartnerMarkedAsScammer;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartnerUnmarkedAsScammer;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivity;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityCreated;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityTypeRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddress;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressChanged;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerNameChanged;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.creation.BusinessPartnerCreated;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.config.BusinessPartnerActivityListener;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBusinessPartnerSetAsBuyer;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBusinessPartnerSetAsSeller;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBusinessPartnerUnsetAsBuyer;
import lombok.RequiredArgsConstructor;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 19.09.2026
 */
@Service
@RequiredArgsConstructor
@RegisterReflectionForBinding(BusinessPartnerCreated.class)
public class BusinessPartnerActivityService implements BusinessPartnerActivityUseCase {

	private final BusinessPartnerActivityRepository businessPartnerActivityRepository;
	private final BusinessPartnerActivityTypeRepository businessPartnerActivityTypeRepository;
	private final BusinessPartnerAddressRepository businessPartnerAddressRepository;
	private final BusinessPartnerRepository businessPartnerRepository;
	private final ApplicationEventPublisher events;

	@BusinessPartnerActivityListener
	public void on(BusinessPartnerCreated event) {
		BusinessPartnerActivity businessPartnerActivity = new BusinessPartnerActivity(event);
		BusinessPartner businessPartner = businessPartnerRepository.getBusinessPartnerById(event.getBusinessPartnerId());
		businessPartnerActivity.setName(businessPartner.getName());
		businessPartnerActivity.setBusinessPartnerId(event.getBusinessPartnerId());
		businessPartnerActivity.setActivityType(businessPartnerActivityTypeRepository.getBusinessPartnerActivityTypeById(1));

		save(businessPartnerActivity);
	}

	@BusinessPartnerActivityListener
	public void on(BusinessPartnerAddressChanged event) {
		BusinessPartnerActivity businessPartnerActivity = new BusinessPartnerActivity(event);
		BusinessPartnerAddress address = businessPartnerAddressRepository.getBusinessPartnerAddressById(event.getBusinessPartnerAddressId());
		businessPartnerActivity.setName(address.getName());
		businessPartnerActivity.setBusinessPartnerId(event.getBusinessPartnerId());
		businessPartnerActivity.setActivityType(businessPartnerActivityTypeRepository.getBusinessPartnerActivityTypeById(3));

		save(businessPartnerActivity);
	}

	@BusinessPartnerActivityListener
	public void on(BusinessPartnerNameChanged event) {
		BusinessPartnerActivity businessPartnerActivity = new BusinessPartnerActivity(event);
		businessPartnerActivity.setName(event.getNameFormatted());
		businessPartnerActivity.setBusinessPartnerId(event.getBusinessPartnerId());
		businessPartnerActivity.setActivityType(businessPartnerActivityTypeRepository.getBusinessPartnerActivityTypeById(2));

		save(businessPartnerActivity);
	}

	@BusinessPartnerActivityListener
	public void on(DeviceBusinessPartnerSetAsSeller event) {
		BusinessPartnerActivity businessPartnerActivity = new BusinessPartnerActivity(event.getExactTimestamp(), event.getActor());
		businessPartnerActivity.setName("#" + event.getDeviceId());
		businessPartnerActivity.setBusinessPartnerId(event.getSellerBusinessPartnerId());
		businessPartnerActivity.setActivityType(businessPartnerActivityTypeRepository.getBusinessPartnerActivityTypeById(4));

		save(businessPartnerActivity);
	}

	@BusinessPartnerActivityListener
	public void on(DeviceBusinessPartnerSetAsBuyer event) {
		BusinessPartnerActivity businessPartnerActivity = new BusinessPartnerActivity(event.getExactTimestamp(), event.getActor());
		businessPartnerActivity.setName("#" + event.getDeviceId());
		businessPartnerActivity.setBusinessPartnerId(event.getBuyerBusinessPartnerId());
		businessPartnerActivity.setActivityType(businessPartnerActivityTypeRepository.getBusinessPartnerActivityTypeById(5));

		save(businessPartnerActivity);
	}

	@BusinessPartnerActivityListener
	public void on(DeviceBusinessPartnerUnsetAsBuyer event) {
		BusinessPartnerActivity businessPartnerActivity = new BusinessPartnerActivity(event.getExactTimestamp(), event.getActor());
		businessPartnerActivity.setName("#" + event.getDeviceId());
		businessPartnerActivity.setBusinessPartnerId(event.getOldBuyerBusinessPartnerId());
		businessPartnerActivity.setActivityType(businessPartnerActivityTypeRepository.getBusinessPartnerActivityTypeById(8));

		save(businessPartnerActivity);
	}

	@BusinessPartnerActivityListener
	public void on(BusinessPartnerMarkedAsScammer event) {
		BusinessPartnerActivity businessPartnerActivity = new BusinessPartnerActivity(event);
		businessPartnerActivity.setName(businessPartnerRepository.getBusinessPartnerById(event.getBusinessPartnerId()).getName());
		businessPartnerActivity.setBusinessPartnerId(event.getBusinessPartnerId());
		businessPartnerActivity.setActivityType(businessPartnerActivityTypeRepository.getBusinessPartnerActivityTypeById(6));

		save(businessPartnerActivity);
	}

	@BusinessPartnerActivityListener
	public void on(BusinessPartnerUnmarkedAsScammer event) {
		BusinessPartnerActivity businessPartnerActivity = new BusinessPartnerActivity(event);
		businessPartnerActivity.setName(businessPartnerRepository.getBusinessPartnerById(event.getBusinessPartnerId()).getName());
		businessPartnerActivity.setBusinessPartnerId(event.getBusinessPartnerId());
		businessPartnerActivity.setActivityType(businessPartnerActivityTypeRepository.getBusinessPartnerActivityTypeById(7));

		save(businessPartnerActivity);
	}

	private void save(BusinessPartnerActivity businessPartnerActivity) {
		Integer businessPartnerActivityId = businessPartnerActivityRepository.saveBusinessPartnerActivity(businessPartnerActivity);

		BusinessPartnerActivityCreated businessPartnerActivityCreatedEvent = BusinessPartnerActivityCreated.builder()
			.source(this)
			.businessPartnerActivityId(businessPartnerActivityId)
			.build();
		events.publishEvent(businessPartnerActivityCreatedEvent);
	}

	@Transactional(readOnly = true)
	@Override
	public List<BusinessPartnerActivityDetails> getActivitiesForBusinessPartner(Integer businessPartnerId) {
		return businessPartnerActivityRepository.getBusinessPartnerActivitiesForBusinessPartner(businessPartnerId)
			.stream()
			.map(this::toDetails)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public BusinessPartnerActivityDetails getActivity(Integer businessPartnerActivityId) {
		return toDetails(businessPartnerActivityRepository.getBusinessPartnerActivityById(businessPartnerActivityId));
	}

	private BusinessPartnerActivityDetails toDetails(BusinessPartnerActivity activity) {
		return BusinessPartnerActivityDetails.builder()
			.businessPartnerActivityId(activity.getId())
			.businessPartnerId(activity.getBusinessPartnerId())
			.action(activity.getActivityType().getName())
			.value(activity.getName())
			.actor(activity.getActor())
			.date(activity.getDate())
			.build();
	}
}