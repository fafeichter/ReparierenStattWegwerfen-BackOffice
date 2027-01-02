package at.reparierenstattwegwerfen.backoffice.device.internal.application.search;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.HardwareConfig;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePartRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.*;
import at.reparierenstattwegwerfen.backoffice.model.ModelApi;
import at.reparierenstattwegwerfen.backoffice.model.ModelAppleSiliconApi;
import at.reparierenstattwegwerfen.backoffice.model.ModelStorageApi;
import at.reparierenstattwegwerfen.backoffice.model.ModelUnifiedMemoryApi;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceSearchServiceListingTests {

	private static final LocalDateTime STATUS_DATE = LocalDateTime.of(2026, 12, 6, 7, 30);

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final ModelApi modelApi = mock(ModelApi.class);
	private final ModelAppleSiliconApi appleSiliconApi = mock(ModelAppleSiliconApi.class);
	private final ModelUnifiedMemoryApi unifiedMemoryApi = mock(ModelUnifiedMemoryApi.class);
	private final ModelStorageApi storageApi = mock(ModelStorageApi.class);
	private final DeviceActivityRepository activityRepository = mock(DeviceActivityRepository.class);
	private final DeviceInstalledSparePartRepository sparePartRepository =
		mock(DeviceInstalledSparePartRepository.class);
	private final DeviceStatusRepository statusRepository = mock(DeviceStatusRepository.class);
	private final DeviceSearchService service = new DeviceSearchService(deviceRepository,
		new DeviceModelLookup(modelApi, appleSiliconApi, unifiedMemoryApi, storageApi), activityRepository,
		sparePartRepository, statusRepository);

	private static DeviceStatus status(int id, DeviceStatusCode code) {
		return DeviceStatus.reconstitute()
			.id(id)
			.code(code)
			.name(code.name())
			.isEndstatus(false)
			.sortOrder(id)
			.deviceStatusClassification(DeviceStatusClassification.reconstitute()
				.id(1)
				.name("Common")
				.code(DeviceStatusClassificationCode.COMMON)
				.build())
			.build();
	}

	private Device device(int id, DeviceStatus status) {
		when(modelApi.getModel(ModelId.of(2))).thenReturn(new NamedIdRef(2, "MacBook Pro"));
		when(appleSiliconApi.getAppleSilicon(11)).thenReturn(new NamedIdRef(11, "M3 Pro"));
		when(unifiedMemoryApi.getUnifiedMemory(12)).thenReturn(new NamedIdRef(12, "18 GB"));
		when(storageApi.getStorage(13)).thenReturn(new NamedIdRef(13, "512 GB"));
		return Device.reconstitute()
			.id(id)
			.modelId(ModelId.of(2))
			.hardwareConfig(new HardwareConfig(11, 12, 13, null))
			.buyingDate(LocalDate.of(2026, 11, 2))
			.status(status)
			.statusDate(STATUS_DATE)
			.purchasePrice(Money.of("450"))
			.build();
	}

	@Test
	void searchesDevicesWithEarningAndLastActivity() {
		Device device = device(7, status(2, DeviceStatusCode.ARRIVED));
		PageQuery query = new PageQuery(0, 10, List.of());
		when(deviceRepository.search(query, false)).thenReturn(new PageResult<>(List.of(device), query, 1));
		when(sparePartRepository.findAllByDeviceIds(List.of(DeviceId.of(7)))).thenReturn(Map.of(DeviceId.of(7),
			List.of(DeviceInstalledSparePart.reconstitute().id(1).priceNet(Money.of("50")).build())));
		when(activityRepository.findLastActivityDates(List.of(DeviceId.of(7))))
			.thenReturn(Map.of(DeviceId.of(7), STATUS_DATE));

		PageResult<DeviceSummary> result = service.search(query, false);

		assertThat(result.getTotalElements()).isEqualTo(1);
		DeviceSummary summary = result.getContent().getFirst();
		assertThat(summary.getDeviceId()).isEqualTo(7);
		assertThat(summary.getStatus()).isEqualTo(new NamedIdRef(2, "ARRIVED"));
		assertThat(summary.getModel()).isEqualTo(new NamedIdRef(2, "MacBook Pro"));
		assertThat(summary.getAppleSilicon()).isEqualTo(new NamedIdRef(11, "M3 Pro"));
		assertThat(summary.getUnifiedMemory()).isEqualTo(new NamedIdRef(12, "18 GB"));
		assertThat(summary.getStorage()).isEqualTo(new NamedIdRef(13, "512 GB"));
		assertThat(summary.getEarning()).isEqualByComparingTo("-500");
		assertThat(summary.getLastActivity()).isEqualTo(STATUS_DATE);
	}

	@Test
	void searchedDevicesWithoutSparePartsAndActivityHaveNoLastActivity() {
		Device device = device(7, status(2, DeviceStatusCode.ARRIVED));
		PageQuery query = new PageQuery(0, 10, List.of());
		when(deviceRepository.search(query, true)).thenReturn(new PageResult<>(List.of(device), query, 1));
		when(sparePartRepository.findAllByDeviceIds(List.of(DeviceId.of(7)))).thenReturn(Map.of());
		when(activityRepository.findLastActivityDates(List.of(DeviceId.of(7)))).thenReturn(Map.of());

		DeviceSummary summary = service.search(query, true).getContent().getFirst();

		assertThat(summary.getEarning()).isEqualByComparingTo("-450");
		assertThat(summary.getLastActivity()).isNull();
	}

	@Test
	void listsAndReturnsOrderedDevices() {
		Device device = device(7, status(1, DeviceStatusCode.CREATED));
		when(deviceRepository.findAllOrdered()).thenReturn(List.of(device));
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);
		DeviceOrderedSummary expected = DeviceOrderedSummary.builder()
			.deviceId(7)
			.statusDate(STATUS_DATE)
			.buyingDate(LocalDate.of(2026, 11, 2))
			.model(new NamedIdRef(2, "MacBook Pro"))
			.appleSilicon(new NamedIdRef(11, "M3 Pro"))
			.unifiedMemory(new NamedIdRef(12, "18 GB"))
			.storage(new NamedIdRef(13, "512 GB"))
			.build();

		assertThat(service.getDevicesOrdered()).isEqualTo(new DeviceListSummary<>(new BigDecimal("450.00"), List.of(expected)));
		assertThat(service.getDeviceOrdered(7)).isEqualTo(expected);
	}

	@Test
	void listsAndReturnsDevicesToFinishWithStatusAndClassification() {
		Device device = device(7, status(3, DeviceStatusCode.IN_REPAIR));
		when(deviceRepository.findAllToFinish()).thenReturn(List.of(device));
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);

		DeviceToFinishSummary single = service.getDeviceToFinish(7);

		assertThat(service.getDevicesToFinish()).isEqualTo(new DeviceListSummary<>(new BigDecimal("450.00"), List.of(single)));
		assertThat(single.getDeviceId()).isEqualTo(7);
		assertThat(single.getStatusDate()).isEqualTo(STATUS_DATE);
		assertThat(single.getStatus().getName()).isEqualTo("IN_REPAIR");
		assertThat(single.getStatus().getEndstatus()).isFalse();
		assertThat(single.getStatus().getSortOrder()).isEqualTo(3);
		assertThat(single.getStatus().getClassification().getName()).isEqualTo("Common");
		assertThat(single.getModel()).isEqualTo(new NamedIdRef(2, "MacBook Pro"));
	}

	@Test
	void aDeviceToFinishWithoutStatusHasNoStatusSummary() {
		Device device = device(7, null);
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);

		assertThat(service.getDeviceToFinish(7).getStatus()).isNull();
	}

	@Test
	void aStatusWithoutClassificationHasNoClassificationSummary() {
		Device device = device(7, DeviceStatus.reconstitute().id(3).code(DeviceStatusCode.IN_REPAIR).build());
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);

		assertThat(service.getDeviceToFinish(7).getStatus().getClassification()).isNull();
	}

	@Test
	void listsAndReturnsDevicesOfferedForSale() {
		Device device = device(7, status(5, DeviceStatusCode.OFFERED_FOR_SALE));
		when(deviceRepository.findAllOfferedForSale()).thenReturn(List.of(device));
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);
		DeviceOfferedForSaleSummary expected = DeviceOfferedForSaleSummary.builder()
			.deviceId(7)
			.statusDate(STATUS_DATE.toLocalDate())
			.model(new NamedIdRef(2, "MacBook Pro"))
			.appleSilicon(new NamedIdRef(11, "M3 Pro"))
			.unifiedMemory(new NamedIdRef(12, "18 GB"))
			.storage(new NamedIdRef(13, "512 GB"))
			.build();

		assertThat(service.getDevicesOfferedForSale()).isEqualTo(new DeviceListSummary<>(new BigDecimal("450.00"), List.of(expected)));
		assertThat(service.getDeviceOfferedForSale(7)).isEqualTo(expected);
	}

	@Test
	void findsDeviceIdsBySerialNumberAndUrlAsPlainIntegers() {
		when(deviceRepository.findIdsBySerialNumber("C02ABCDE1234")).thenReturn(List.of(DeviceId.of(1), DeviceId.of(2)));
		when(deviceRepository.findIdsByUrl("https://www.willhaben.at/iad/object?adId=1"))
			.thenReturn(List.of(DeviceId.of(3)));

		assertThat(service.findDeviceIdsBySerialNumber("C02ABCDE1234")).containsExactly(1, 2);
		assertThat(service.findDeviceIdsByUrl("https://www.willhaben.at/iad/object?adId=1")).containsExactly(3);
	}

	@Test
	void totalCostOfAListIsTheSumOfPurchasePricesAndSpareParts() {
		List<Device> devices = List.of(device(7, null), device(8, null));
		when(deviceRepository.findAllOrdered()).thenReturn(devices);
		when(deviceRepository.findAllToFinish()).thenReturn(devices);
		when(deviceRepository.findAllOfferedForSale()).thenReturn(devices);
		when(sparePartRepository.findAllByDeviceIds(List.of(DeviceId.of(7), DeviceId.of(8))))
			.thenReturn(Map.of(DeviceId.of(7), List.of(
				DeviceInstalledSparePart.reconstitute().id(1).priceNet(Money.of("79.90")).build(),
				DeviceInstalledSparePart.reconstitute().id(2).priceNet(Money.of("20.00")).build())));
		BigDecimal expected = new BigDecimal("999.90");

		assertThat(service.getTotalCostOfDevicesOrdered()).isEqualTo(expected);
		assertThat(service.getTotalCostOfDevicesToFinish()).isEqualTo(expected);
		assertThat(service.getTotalCostOfDevicesOfferedForSale()).isEqualTo(expected);
		assertThat(service.getDevicesOfferedForSale().getTotalCost()).isEqualTo(expected);
	}

	@Test
	void anEmptyListCostsNothing() {
		when(deviceRepository.findAllOrdered()).thenReturn(List.of());

		assertThat(service.getTotalCostOfDevicesOrdered()).isEqualTo(new BigDecimal("0.00"));
	}
}