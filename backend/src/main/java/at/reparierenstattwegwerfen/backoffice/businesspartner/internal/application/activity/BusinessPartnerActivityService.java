package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.activity;

import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBuyerAssigned;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBuyerRemoved;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceSellerAssigned;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.activity.BusinessPartnerActivityUseCase;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.activity.BusinessPartnerActivityView;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivity;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityCreated;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityType;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityTypeRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerAddressChanged;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerCreated;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerEvent;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerMarkedAsScammer;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerNameChanged;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerUnmarkedAsScammer;
import lombok.RequiredArgsConstructor;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
	private final ApplicationEventPublisher events;

	@BusinessPartnerActivityListener
	public void on(BusinessPartnerCreated event) {
		String name = businessPartnerRepository.getById(event.getBusinessPartnerId()).getName();
		record(event, BusinessPartnerActivityType.ID_CREATED, name);
	}

	@BusinessPartnerActivityListener
	public void on(BusinessPartnerAddressChanged event) {
		String name = businessPartnerRepository.getById(event.getBusinessPartnerId()).getAddress().getName();
		record(event, BusinessPartnerActivityType.ID_ADDRESS_CHANGED, name);
	}

	@BusinessPartnerActivityListener
	public void on(BusinessPartnerNameChanged event) {
		record(event, BusinessPartnerActivityType.ID_NAME_CHANGED, event.getNameFormatted());
	}

	@BusinessPartnerActivityListener
	public void on(DeviceSellerAssigned event) {
		saveActivity(BusinessPartnerActivity.record(
			event.getOccurredAt(), event.getActor(), event.getSellerBusinessPartnerId(),
			activityType(BusinessPartnerActivityType.ID_ASSIGNED_AS_SELLER), "#" + event.getDeviceId()));
	}

	@BusinessPartnerActivityListener
	public void on(DeviceBuyerAssigned event) {
		saveActivity(BusinessPartnerActivity.record(
			event.getOccurredAt(), event.getActor(), event.getBuyerBusinessPartnerId(),
			activityType(BusinessPartnerActivityType.ID_ASSIGNED_AS_BUYER), "#" + event.getDeviceId()));
	}

	@BusinessPartnerActivityListener
	public void on(DeviceBuyerRemoved event) {
		saveActivity(BusinessPartnerActivity.record(
			event.getOccurredAt(), event.getActor(), event.getOldBuyerBusinessPartnerId(),
			activityType(BusinessPartnerActivityType.ID_REMOVED_AS_BUYER), "#" + event.getDeviceId()));
	}

	@BusinessPartnerActivityListener
	public void on(BusinessPartnerMarkedAsScammer event) {
		String name = businessPartnerRepository.getById(event.getBusinessPartnerId()).getName();
		record(event, BusinessPartnerActivityType.ID_MARKED_AS_SCAMMER, name);
	}

	@BusinessPartnerActivityListener
	public void on(BusinessPartnerUnmarkedAsScammer event) {
		String name = businessPartnerRepository.getById(event.getBusinessPartnerId()).getName();
		record(event, BusinessPartnerActivityType.ID_UNMARKED_AS_SCAMMER, name);
	}

	@Transactional(readOnly = true)
	@Override
	public List<BusinessPartnerActivityView> getActivitiesForBusinessPartner(Integer businessPartnerId) {
		return businessPartnerActivityRepository.getAllByBusinessPartnerId(businessPartnerId)
			.stream()
			.map(this::toView)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public BusinessPartnerActivityView getActivity(Integer businessPartnerActivityId) {
		return toView(businessPartnerActivityRepository.getById(businessPartnerActivityId));
	}

	private void record(BusinessPartnerEvent event, int activityTypeId, String name) {
		saveActivity(BusinessPartnerActivity.record(
			event.getOccurredAt(), event.getActor(), event.getBusinessPartnerId(), activityType(activityTypeId), name));
	}

	private BusinessPartnerActivityType activityType(int activityTypeId) {
		return businessPartnerActivityTypeRepository.getById(activityTypeId);
	}

	private void saveActivity(BusinessPartnerActivity activity) {
		Integer businessPartnerActivityId = businessPartnerActivityRepository.save(activity).getId();

		BusinessPartnerActivityCreated businessPartnerActivityCreatedEvent = BusinessPartnerActivityCreated.builder()
			.businessPartnerActivityId(businessPartnerActivityId)
			.build();
		events.publishEvent(businessPartnerActivityCreatedEvent);
	}

	private BusinessPartnerActivityView toView(BusinessPartnerActivity activity) {
		return BusinessPartnerActivityView.builder()
			.businessPartnerActivityId(activity.getId())
			.businessPartnerId(activity.getBusinessPartnerId())
			.action(activity.getActivityType().getName())
			.value(activity.getName())
			.actor(activity.getActor())
			.date(activity.getDate())
			.build();
	}
}