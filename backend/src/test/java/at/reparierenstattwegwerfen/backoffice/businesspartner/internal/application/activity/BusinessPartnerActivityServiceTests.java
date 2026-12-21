package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.activity;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.*;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.*;
import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceBuyerAssigned;
import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceBuyerRemoved;
import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceSellerAssigned;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class BusinessPartnerActivityServiceTests {

	private static final LocalDateTime DATE = LocalDateTime.of(2026, 12, 2, 9, 0);

	private final BusinessPartnerActivityRepository activityRepository = mock(BusinessPartnerActivityRepository.class);
	private final BusinessPartnerActivityTypeRepository typeRepository = mock(BusinessPartnerActivityTypeRepository.class);
	private final BusinessPartnerRepository partnerRepository = mock(BusinessPartnerRepository.class);
	private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
	private final BusinessPartnerActivityService service = new BusinessPartnerActivityService(activityRepository,
		typeRepository, partnerRepository, eventPublisher);

	private BusinessPartnerActivity recordedActivity(BusinessPartnerActivityTypeCode code) {
		BusinessPartnerActivityType type = BusinessPartnerActivityType.builder().id(1).name(code.name()).code(code).build();
		when(typeRepository.getByCode(code)).thenReturn(type);
		BusinessPartnerActivity saved = BusinessPartnerActivity.reconstitute().id(99).build();
		when(activityRepository.save(any(BusinessPartnerActivity.class))).thenReturn(saved);
		return saved;
	}

	private BusinessPartnerActivity savedActivity() {
		ArgumentCaptor<BusinessPartnerActivity> captor = ArgumentCaptor.forClass(BusinessPartnerActivity.class);
		verify(activityRepository).save(captor.capture());
		return captor.getValue();
	}

	private void assertCreatedEventPublished() {
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(eventPublisher).publishEvent(captor.capture());
		assertThat(captor.getValue()).isInstanceOfSatisfying(BusinessPartnerActivityCreated.class,
			event -> assertThat(event.getBusinessPartnerActivityId()).isEqualTo(99));
	}

	private void givenPartner() {
		when(partnerRepository.getById(BusinessPartnerId.of(5))).thenReturn(BusinessPartnerPerson.reconstitute()
			.id(5)
			.firstName("Max")
			.lastName("Mustermann")
			.address(BusinessPartnerAddress.reconstitute().id(8).street("Hauptstrasse").build())
			.build());
	}

	@Test
	void recordsTheCreationWithThePartnerName() {
		recordedActivity(BusinessPartnerActivityTypeCode.CREATED);
		givenPartner();

		service.on(BusinessPartnerCreated.builder().actor(Actor.of("tester")).businessPartnerId(5).build());

		BusinessPartnerActivity activity = savedActivity();
		assertThat(activity.getName()).isEqualTo("Max Mustermann");
		assertThat(activity.getActor()).isEqualTo("tester");
		assertThat(activity.getBusinessPartnerId()).isEqualTo(BusinessPartnerId.of(5));
		assertThat(activity.getActivityType().getCode()).isEqualTo(BusinessPartnerActivityTypeCode.CREATED);
		assertCreatedEventPublished();
	}

	@Test
	void recordsTheAddressChange() {
		recordedActivity(BusinessPartnerActivityTypeCode.ADDRESS_CHANGED);
		givenPartner();

		service.on(BusinessPartnerAddressChanged.builder()
			.actor(Actor.of("tester"))
			.businessPartnerId(5)
			.businessPartnerAddressId(8)
			.build());

		assertThat(savedActivity().getActivityType().getCode())
			.isEqualTo(BusinessPartnerActivityTypeCode.ADDRESS_CHANGED);
		assertCreatedEventPublished();
	}

	@Test
	void recordsTheNameChangeWithTheFormattedName() {
		recordedActivity(BusinessPartnerActivityTypeCode.NAME_CHANGED);

		service.on(BusinessPartnerNameChanged.builder()
			.actor(Actor.of("tester"))
			.businessPartnerId(5)
			.firstName("Erika")
			.lastName("Musterfrau")
			.build());

		BusinessPartnerActivity activity = savedActivity();
		assertThat(activity.getName()).isEqualTo("Erika Musterfrau");
		assertThat(activity.getActivityType().getCode()).isEqualTo(BusinessPartnerActivityTypeCode.NAME_CHANGED);
		assertCreatedEventPublished();
	}

	@Test
	void recordsTheAssignmentAsSellerWithTheDeviceReference() {
		recordedActivity(BusinessPartnerActivityTypeCode.ASSIGNED_AS_SELLER);

		service.on(DeviceSellerAssigned.builder().actor(Actor.of("tester")).deviceId(7).sellerBusinessPartnerId(5).build());

		BusinessPartnerActivity activity = savedActivity();
		assertThat(activity.getName()).isEqualTo("#7");
		assertThat(activity.getBusinessPartnerId()).isEqualTo(BusinessPartnerId.of(5));
		assertThat(activity.getActivityType().getCode()).isEqualTo(BusinessPartnerActivityTypeCode.ASSIGNED_AS_SELLER);
		assertCreatedEventPublished();
	}

	@Test
	void recordsTheAssignmentAsBuyerWithTheDeviceReference() {
		recordedActivity(BusinessPartnerActivityTypeCode.ASSIGNED_AS_BUYER);

		service.on(DeviceBuyerAssigned.builder().actor(Actor.of("tester")).deviceId(7).buyerBusinessPartnerId(5).build());

		BusinessPartnerActivity activity = savedActivity();
		assertThat(activity.getName()).isEqualTo("#7");
		assertThat(activity.getActivityType().getCode()).isEqualTo(BusinessPartnerActivityTypeCode.ASSIGNED_AS_BUYER);
		assertCreatedEventPublished();
	}

	@Test
	void recordsTheRemovalAsBuyerForTheOldBuyer() {
		recordedActivity(BusinessPartnerActivityTypeCode.REMOVED_AS_BUYER);

		service.on(DeviceBuyerRemoved.builder().actor(Actor.of("tester")).deviceId(7).oldBuyerBusinessPartnerId(4).build());

		BusinessPartnerActivity activity = savedActivity();
		assertThat(activity.getBusinessPartnerId()).isEqualTo(BusinessPartnerId.of(4));
		assertThat(activity.getName()).isEqualTo("#7");
		assertCreatedEventPublished();
	}

	@Test
	void recordsMarkingAndUnmarkingAsScammer() {
		recordedActivity(BusinessPartnerActivityTypeCode.MARKED_AS_SCAMMER);
		givenPartner();

		service.on(BusinessPartnerMarkedAsScammer.builder().actor(Actor.of("tester")).businessPartnerId(5).build());

		assertThat(savedActivity().getActivityType().getCode())
			.isEqualTo(BusinessPartnerActivityTypeCode.MARKED_AS_SCAMMER);
	}

	@Test
	void recordsUnmarkingAsScammer() {
		recordedActivity(BusinessPartnerActivityTypeCode.UNMARKED_AS_SCAMMER);
		givenPartner();

		service.on(BusinessPartnerUnmarkedAsScammer.builder().actor(Actor.of("tester")).businessPartnerId(5).build());

		assertThat(savedActivity().getActivityType().getCode())
			.isEqualTo(BusinessPartnerActivityTypeCode.UNMARKED_AS_SCAMMER);
	}

	@Test
	void listsAndResolvesActivitiesAsDetails() {
		BusinessPartnerActivity activity = BusinessPartnerActivity.reconstitute()
			.id(3)
			.name("Max Mustermann")
			.actor("tester")
			.businessPartnerId(BusinessPartnerId.of(5))
			.activityType(BusinessPartnerActivityType.builder()
				.id(1)
				.name("Created")
				.code(BusinessPartnerActivityTypeCode.CREATED)
				.build())
			.date(DATE)
			.build();
		when(activityRepository.getAllByBusinessPartnerId(BusinessPartnerId.of(5))).thenReturn(List.of(activity));
		when(activityRepository.getById(3)).thenReturn(activity);
		BusinessPartnerActivityDetails expected = BusinessPartnerActivityDetails.builder()
			.businessPartnerActivityId(3)
			.businessPartnerId(5)
			.action("Created")
			.value("Max Mustermann")
			.actor("tester")
			.date(DATE)
			.build();

		assertThat(service.getActivitiesForBusinessPartner(5)).containsExactly(expected);
		assertThat(service.getActivity(3)).isEqualTo(expected);
	}
}