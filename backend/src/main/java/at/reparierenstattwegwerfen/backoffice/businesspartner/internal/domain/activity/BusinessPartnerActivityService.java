package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartner;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartnerMarkedAsScammer;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartnerUnmarkedAsScammer;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddress;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressChanged;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerNameChanged;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.creation.BusinessPartnerCreated;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerActivityDto;
import at.reparierenstattwegwerfen.backoffice.event.DeviceBusinessPartnerSetAsBuyer;
import at.reparierenstattwegwerfen.backoffice.event.DeviceBusinessPartnerSetAsSeller;
import at.reparierenstattwegwerfen.backoffice.event.DeviceBusinessPartnerUnsetAsBuyer;
import lombok.RequiredArgsConstructor;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 19.09.2026
 */
@Service
@RequiredArgsConstructor
@RegisterReflectionForBinding(BusinessPartnerCreated.class)
public class BusinessPartnerActivityService {

	private final BusinessPartnerActivityRepository businessPartnerActivityRepository;
	private final BusinessPartnerActivityTypeRepository businessPartnerActivityTypeRepository;
	private final BusinessPartnerAddressRepository businessPartnerAddressRepository;
	private final BusinessPartnerRepository businessPartnerRepository;
	private final ApplicationEventPublisher events;

	@TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
	public void on(BusinessPartnerCreated event) {
		BusinessPartnerActivity businessPartnerActivity = new BusinessPartnerActivity(event);
		BusinessPartner businessPartner = businessPartnerRepository.getById(event.getBusinessPartnerId());
		businessPartnerActivity.setName(businessPartner.getName());
		businessPartnerActivity.setBusinessPartnerId(event.getBusinessPartnerId());
		businessPartnerActivity.setActivityType(businessPartnerActivityTypeRepository.getById(1));

		save(businessPartnerActivity);
	}

	@TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
	public void on(BusinessPartnerAddressChanged event) {
		BusinessPartnerActivity businessPartnerActivity = new BusinessPartnerActivity(event);
		BusinessPartnerAddress address = businessPartnerAddressRepository.getById(event.getBusinessPartnerAddressId());
		businessPartnerActivity.setName(address.toString());
		businessPartnerActivity.setBusinessPartnerId(event.getBusinessPartnerId());
		businessPartnerActivity.setActivityType(businessPartnerActivityTypeRepository.getById(3));

		save(businessPartnerActivity);
	}

	@TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
	public void on(BusinessPartnerNameChanged event) {
		BusinessPartnerActivity businessPartnerActivity = new BusinessPartnerActivity(event);
		businessPartnerActivity.setName(event.getNameFormatted());
		businessPartnerActivity.setBusinessPartnerId(event.getBusinessPartnerId());
		businessPartnerActivity.setActivityType(businessPartnerActivityTypeRepository.getById(2));

		save(businessPartnerActivity);
	}

	@TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
	public void on(DeviceBusinessPartnerSetAsSeller event) {
		BusinessPartnerActivity businessPartnerActivity = new BusinessPartnerActivity(event.getExactTimestamp(), event.getActor());
		businessPartnerActivity.setName("#" + event.getDeviceId());
		businessPartnerActivity.setBusinessPartnerId(event.getSellerBusinessPartnerId());
		businessPartnerActivity.setActivityType(businessPartnerActivityTypeRepository.getById(4));

		save(businessPartnerActivity);
	}

	@TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
	public void on(DeviceBusinessPartnerSetAsBuyer event) {
		BusinessPartnerActivity businessPartnerActivity = new BusinessPartnerActivity(event.getExactTimestamp(), event.getActor());
		businessPartnerActivity.setName("#" + event.getDeviceId());
		businessPartnerActivity.setBusinessPartnerId(event.getBuyerBusinessPartnerId());
		businessPartnerActivity.setActivityType(businessPartnerActivityTypeRepository.getById(5));

		save(businessPartnerActivity);
	}

	@TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
	public void on(DeviceBusinessPartnerUnsetAsBuyer event) {
		BusinessPartnerActivity businessPartnerActivity = new BusinessPartnerActivity(event.getExactTimestamp(), event.getActor());
		businessPartnerActivity.setName("#" + event.getDeviceId());
		businessPartnerActivity.setBusinessPartnerId(event.getOldBuyerBusinessPartnerId());
		businessPartnerActivity.setActivityType(businessPartnerActivityTypeRepository.getById(8));

		save(businessPartnerActivity);
	}

	@TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
	public void on(BusinessPartnerMarkedAsScammer event) {
		BusinessPartnerActivity businessPartnerActivity = new BusinessPartnerActivity(event);
		businessPartnerActivity.setName(businessPartnerRepository.getById(event.getBusinessPartnerId()).getName());
		businessPartnerActivity.setBusinessPartnerId(event.getBusinessPartnerId());
		businessPartnerActivity.setActivityType(businessPartnerActivityTypeRepository.getById(6));

		save(businessPartnerActivity);
	}

	@TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
	public void on(BusinessPartnerUnmarkedAsScammer event) {
		BusinessPartnerActivity businessPartnerActivity = new BusinessPartnerActivity(event);
		businessPartnerActivity.setName(businessPartnerRepository.getById(event.getBusinessPartnerId()).getName());
		businessPartnerActivity.setBusinessPartnerId(event.getBusinessPartnerId());
		businessPartnerActivity.setActivityType(businessPartnerActivityTypeRepository.getById(7));

		save(businessPartnerActivity);
	}

	private void save(BusinessPartnerActivity businessPartnerActivity) {
		Integer businessPartnerActivityId = businessPartnerActivityRepository.save(businessPartnerActivity);

		BusinessPartnerActivityCreated businessPartnerActivityCreatedEvent = BusinessPartnerActivityCreated.builder()
			.source(this)
			.businessPartnerActivityId(businessPartnerActivityId)
			.build();
		events.publishEvent(businessPartnerActivityCreatedEvent);
	}

	@Transactional(readOnly = true)
	public List<BusinessPartnerActivityDto> getActivitiesForBusinessPartner(Integer businessPartnerId) {
		return businessPartnerActivityRepository.getByBusinessPartnerIdWithRelations(businessPartnerId)
			.stream()
			.map(activity ->
				BusinessPartnerActivityDto.builder()
					.businessPartnerActivityId(activity.getId())
					.action(activity.getActivityType().getName())
					.value(activity.getName())
					.actor(activity.getActor())
					.date(activity.getDate())
					.build())
			.toList();
	}
}