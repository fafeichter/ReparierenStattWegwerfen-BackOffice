package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.activity;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.*;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.*;
import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceBuyerAssigned;
import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceBuyerRemoved;
import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceSellerAssigned;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import lombok.RequiredArgsConstructor;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityTypeCode.*;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Service
@RequiredArgsConstructor
@RegisterReflectionForBinding(BusinessPartnerCreated.class)
public class BusinessPartnerActivityService implements BusinessPartnerActivityUseCase {

	private final BusinessPartnerActivityRepository businessPartnerActivityRepository;
	private final BusinessPartnerActivityTypeRepository businessPartnerActivityTypeRepository;
	private final BusinessPartnerRepository businessPartnerRepository;
	private final ApplicationEventPublisher applicationEventPublisher;

	@BusinessPartnerActivityListener
	public void on(BusinessPartnerCreated event) {
		String name = businessPartnerRepository.getById(BusinessPartnerId.of(event.getBusinessPartnerId())).getName();
		record(event, CREATED, name);
	}

	@BusinessPartnerActivityListener
	public void on(BusinessPartnerAddressChanged event) {
		String name = businessPartnerRepository.getById(BusinessPartnerId.of(event.getBusinessPartnerId())).getAddress().getName();
		record(event, ADDRESS_CHANGED, name);
	}

	@BusinessPartnerActivityListener
	public void on(BusinessPartnerNameChanged event) {
		record(event, NAME_CHANGED, event.getNameFormatted());
	}

	@BusinessPartnerActivityListener
	public void on(DeviceSellerAssigned event) {
		saveActivity(BusinessPartnerActivity.record(
			event.getOccurredAt(), event.getActor(), BusinessPartnerId.of(event.getSellerBusinessPartnerId()),
			activityType(ASSIGNED_AS_SELLER), "#" + event.getDeviceId()));
	}

	@BusinessPartnerActivityListener
	public void on(DeviceBuyerAssigned event) {
		saveActivity(BusinessPartnerActivity.record(
			event.getOccurredAt(), event.getActor(), BusinessPartnerId.of(event.getBuyerBusinessPartnerId()),
			activityType(ASSIGNED_AS_BUYER), "#" + event.getDeviceId()));
	}

	@BusinessPartnerActivityListener
	public void on(DeviceBuyerRemoved event) {
		saveActivity(BusinessPartnerActivity.record(
			event.getOccurredAt(), event.getActor(), BusinessPartnerId.of(event.getOldBuyerBusinessPartnerId()),
			activityType(REMOVED_AS_BUYER), "#" + event.getDeviceId()));
	}

	@BusinessPartnerActivityListener
	public void on(BusinessPartnerMarkedAsScammer event) {
		String name = businessPartnerRepository.getById(BusinessPartnerId.of(event.getBusinessPartnerId())).getName();
		record(event, MARKED_AS_SCAMMER, name);
	}

	@BusinessPartnerActivityListener
	public void on(BusinessPartnerUnmarkedAsScammer event) {
		String name = businessPartnerRepository.getById(BusinessPartnerId.of(event.getBusinessPartnerId())).getName();
		record(event, UNMARKED_AS_SCAMMER, name);
	}

	@Transactional(readOnly = true)
	@Override
	public List<BusinessPartnerActivityDetails> getActivitiesForBusinessPartner(Integer businessPartnerId) {
		return businessPartnerActivityRepository.getAllByBusinessPartnerId(BusinessPartnerId.of(businessPartnerId))
			.stream()
			.map(this::toDetails)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public BusinessPartnerActivityDetails getActivity(Integer businessPartnerActivityId) {
		return toDetails(businessPartnerActivityRepository.getById(businessPartnerActivityId));
	}

	private void record(AbstractBusinessPartnerEvent event, BusinessPartnerActivityTypeCode activityTypeCode, String name) {
		saveActivity(BusinessPartnerActivity.record(
			event.getOccurredAt(), event.getActor(), BusinessPartnerId.of(event.getBusinessPartnerId()),
			activityType(activityTypeCode), name));
	}

	private BusinessPartnerActivityType activityType(BusinessPartnerActivityTypeCode activityTypeCode) {
		return businessPartnerActivityTypeRepository.getByCode(activityTypeCode);
	}

	private void saveActivity(BusinessPartnerActivity activity) {
		Integer businessPartnerActivityId = businessPartnerActivityRepository.save(activity).getId();

		BusinessPartnerActivityCreated businessPartnerActivityCreatedEvent = BusinessPartnerActivityCreated.builder()
			.businessPartnerActivityId(businessPartnerActivityId)
			.build();
		applicationEventPublisher.publishEvent(businessPartnerActivityCreatedEvent);
	}

	private BusinessPartnerActivityDetails toDetails(BusinessPartnerActivity activity) {
		return BusinessPartnerActivityDetails.builder()
			.businessPartnerActivityId(activity.getId())
			.businessPartnerId(activity.getBusinessPartnerId().value())
			.action(activity.getActivityType().getName())
			.value(activity.getName())
			.actor(activity.getActor())
			.date(activity.getDate())
			.build();
	}
}