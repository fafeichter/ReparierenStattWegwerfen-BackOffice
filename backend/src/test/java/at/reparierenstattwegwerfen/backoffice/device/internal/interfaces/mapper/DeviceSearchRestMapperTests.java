package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.search.*;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.*;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceSearchRestMapperTests {

	private static final LocalDateTime STATUS_DATE = LocalDateTime.of(2026, 12, 6, 7, 30);

	private final DeviceSearchRestMapper mapper = new DeviceSearchRestMapperImpl();

	private static DeviceToFinishSummary summary(boolean withClassification) {
		DeviceToFinishSummary.StatusClassification classification = withClassification
			? DeviceToFinishSummary.StatusClassification.builder().id(1).name("Common").build()
			: null;
		return DeviceToFinishSummary.builder()
			.deviceId(7)
			.status(DeviceToFinishSummary.Status.builder()
				.id(3)
				.name("In repair")
				.endstatus(false)
				.sortOrder(30)
				.classification(classification)
				.build())
			.statusDate(STATUS_DATE)
			.model(new NamedIdRef(2, "MacBook Pro"))
			.appleSilicon(new NamedIdRef(4, "M3 Pro"))
			.unifiedMemory(new NamedIdRef(5, "18 GB"))
			.storage(new NamedIdRef(6, "512 GB"))
			.build();
	}

	@Test
	void mapsADeviceToFinishWithStatusAndClassification() {
		DeviceToFinishResponse response = mapper.toToFinishResponse(summary(true));

		assertThat(response.getDeviceId()).isEqualTo(7);
		assertThat(response.getStatusDate()).isEqualTo(STATUS_DATE);
		assertThat(response.getStatus().getId()).isEqualTo(3);
		assertThat(response.getStatus().getName()).isEqualTo("In repair");
		assertThat(response.getStatus().getIsEndstatus()).isFalse();
		assertThat(response.getStatus().getSortOrder()).isEqualTo(30);
		assertThat(response.getStatus().getDeviceStatusClassification().getId()).isEqualTo(1);
		assertThat(response.getStatus().getDeviceStatusClassification().getName()).isEqualTo("Common");
		assertThat(response.getModel().getName()).isEqualTo("MacBook Pro");
		assertThat(response.getAppleSilicon().getName()).isEqualTo("M3 Pro");
		assertThat(response.getUnifiedMemory().getName()).isEqualTo("18 GB");
		assertThat(response.getStorage().getName()).isEqualTo("512 GB");
	}

	@Test
	void statusWithoutClassificationHasNoClassificationResponse() {
		DeviceToFinishResponse response = mapper.toToFinishResponse(summary(false));

		assertThat(response.getStatus().getDeviceStatusClassification()).isNull();
	}

	@Test
	void mapsEveryDeviceToFinishOfAList() {
		List<DeviceToFinishResponse> responses = mapper.toToFinishResponses(List.of(summary(true), summary(false)));

		assertThat(responses).hasSize(2);
		assertThat(responses).extracting(DeviceToFinishResponse::getDeviceId).containsExactly(7, 7);
	}

	@Test
	void missingStatusAndMissingSummaryAreMappedToNull() {
		assertThat(mapper.toToFinishResponse(null)).isNull();
		assertThat(mapper.toStatusResponse(null)).isNull();
	}

	@Test
	void mapsADeviceSummary() {
		DeviceSummary summary = DeviceSummary.builder()
			.deviceId(9)
			.status(new NamedIdRef(1, "Created"))
			.model(new NamedIdRef(2, "MacBook Pro"))
			.earning(new BigDecimal("12.50"))
			.lastActivity(STATUS_DATE)
			.build();

		DeviceResponse response = mapper.toDeviceResponse(summary);

		assertThat(response.getDeviceId()).isEqualTo(9);
		assertThat(response.getStatus()).isEqualTo(NamedIdResponse.builder().id(1).name("Created").build());
		assertThat(response.getModel().getName()).isEqualTo("MacBook Pro");
		assertThat(response.getAppleSilicon()).isNull();
		assertThat(response.getEarning()).isEqualByComparingTo("12.50");
		assertThat(response.getLastActivity()).isEqualTo(STATUS_DATE);
	}

	@Test
	void mapsTheTotalCostBesideTheDevicesOfEveryList() {
		BigDecimal totalCost = new BigDecimal("779.89");

		DevicesOrderedResponse ordered = mapper.toDevicesOrderedResponse(
			new DeviceListSummary<>(totalCost, List.of(DeviceOrderedSummary.builder().deviceId(1).build())));
		DevicesToFinishResponse toFinish = mapper.toDevicesToFinishResponse(
			new DeviceListSummary<>(totalCost, List.of(summary(true))));
		DevicesOfferedForSaleResponse offeredForSale = mapper.toDevicesOfferedForSaleResponse(
			new DeviceListSummary<>(totalCost, List.of(DeviceOfferedForSaleSummary.builder().deviceId(3).build())));

		assertThat(ordered.getTotalCost()).isEqualTo(totalCost);
		assertThat(ordered.getDevices()).extracting(DeviceOrderedResponse::getDeviceId).containsExactly(1);
		assertThat(toFinish.getTotalCost()).isEqualTo(totalCost);
		assertThat(toFinish.getDevices()).extracting(DeviceToFinishResponse::getDeviceId).containsExactly(7);
		assertThat(offeredForSale.getTotalCost()).isEqualTo(totalCost);
		assertThat(offeredForSale.getDevices()).extracting(DeviceOfferedForSaleResponse::getDeviceId).containsExactly(3);
	}
}