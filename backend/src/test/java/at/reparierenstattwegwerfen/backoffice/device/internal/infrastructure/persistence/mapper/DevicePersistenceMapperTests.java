package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DefectConfirmation;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.HardwareConfig;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.SerialNumber;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.SellingAccessories;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusClassificationCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.*;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.AdUrl;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ModelId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DevicePersistenceMapperTests {

	private static final LocalDateTime STATUS_DATE = LocalDateTime.of(2026, 12, 1, 10, 30);

	private final DevicePersistenceMapper mapper = new DevicePersistenceMapperImpl();

	private static DeviceStatusEntity statusEntity() {
		DeviceStatusClassificationEntity classification = new DeviceStatusClassificationEntity();
		classification.setId(1);
		classification.setName("Common");
		classification.setCode(DeviceStatusClassificationCode.COMMON);

		DeviceStatusEntity status = new DeviceStatusEntity();
		status.setId(6);
		status.setName("Sold");
		status.setCode(DeviceStatusCode.SOLD);
		status.setIsEndstatus(true);
		status.setSortOrder(60);
		status.setDeviceStatusClassification(classification);
		return status;
	}

	private static DeviceGradeEntity gradeEntity() {
		DeviceGradeEntity grade = new DeviceGradeEntity();
		grade.setId(2);
		grade.setTier("A");
		grade.setDescription("Like new");
		grade.setSortOrder(20);
		return grade;
	}

	private static DeviceBatteryStatusEntity batteryStatusEntity() {
		DeviceBatteryStatusEntity batteryStatus = new DeviceBatteryStatusEntity();
		batteryStatus.setId(3);
		batteryStatus.setName("Not replaced");
		batteryStatus.setCode(DeviceBatteryStatusCode.NOT_REPLACED);
		batteryStatus.setSortOrder(30);
		return batteryStatus;
	}

	private static DeviceEntity fullEntity() {
		DeviceEntity entity = new DeviceEntity();
		entity.setId(7);
		entity.setVersion(3);
		entity.setModelId(2);
		entity.setBuyingDate(LocalDate.of(2026, 11, 2));
		entity.setModelAppleSiliconId(11);
		entity.setModelAppleSiliconUnifiedMemoryId(12);
		entity.setModelStorageId(13);
		entity.setModelColorId(14);
		entity.setUrl("https://www.willhaben.at/iad/object?adId=1");
		entity.setSerialNumber("C02ABCDE1234");
		entity.setStatus(statusEntity());
		entity.setStatusDate(STATUS_DATE);
		entity.setSellerBusinessPartnerId(21);
		entity.setBuyerBusinessPartnerId(22);
		entity.setPurchasePrice(new BigDecimal("450.00"));
		entity.setGrade(gradeEntity());
		entity.setReportedDefect("Display flickers");
		entity.setReportedDefectConfirmed(false);
		entity.setCorrectedDefect("Loose cable");
		entity.setSellingDate(LocalDate.of(2026, 12, 5));
		entity.setSellingAccessoryCharger(true);
		entity.setSellingAccessoryChargingCable(false);
		entity.setSellingAccessoryOriginalPackaging(true);
		entity.setBatteryMaximumCapacity(88);
		entity.setBatteryCycleCount(150);
		entity.setBatteryStatus(batteryStatusEntity());
		entity.setSellingPrice(new BigDecimal("700.00"));
		entity.setInvoiceNumber(42);
		return entity;
	}

	@Test
	void mapsEveryColumnOfTheEntityIntoTheDomainModel() {
		Device device = mapper.toDomain(fullEntity());

		assertThat(device.getId()).isEqualTo(7);
		assertThat(device.getVersion()).isEqualTo(3);
		assertThat(device.getModelId()).isEqualTo(ModelId.of(2));
		assertThat(device.getBuyingDate()).isEqualTo(LocalDate.of(2026, 11, 2));
		assertThat(device.getHardwareConfig()).isEqualTo(new HardwareConfig(11, 12, 13, 14));
		assertThat(device.getUrl()).isEqualTo(AdUrl.of("https://www.willhaben.at/iad/object?adId=1"));
		assertThat(device.getSerialNumber()).isEqualTo(SerialNumber.of("C02ABCDE1234"));
		assertThat(device.getStatus().getCode()).isEqualTo(DeviceStatusCode.SOLD);
		assertThat(device.getStatus().getDeviceStatusClassification().getCode())
			.isEqualTo(DeviceStatusClassificationCode.COMMON);
		assertThat(device.getStatusDate()).isEqualTo(STATUS_DATE);
		assertThat(device.getSellerBusinessPartnerId()).isEqualTo(BusinessPartnerId.of(21));
		assertThat(device.getBuyerBusinessPartnerId()).isEqualTo(BusinessPartnerId.of(22));
		assertThat(device.getPurchasePrice()).isEqualTo(Money.of("450.00"));
		assertThat(device.getGrade().getTier()).isEqualTo("A");
		assertThat(device.getReportedDefect()).isEqualTo("Display flickers");
		assertThat(device.getDefectConfirmation()).isEqualTo(DefectConfirmation.NOT_CONFIRMED);
		assertThat(device.getCorrectedDefect()).isEqualTo("Loose cable");
		assertThat(device.getSellingDetails().getDate()).isEqualTo(LocalDate.of(2026, 12, 5));
		assertThat(device.getSellingDetails().getPrice()).isEqualTo(Money.of("700.00"));
		assertThat(device.getSellingAccessories()).isEqualTo(new SellingAccessories(true, false, true));
		assertThat(device.getBatteryHealth()).isEqualTo(new BatteryHealth(88, 150));
		assertThat(device.getBatteryStatus().getCode()).isEqualTo(DeviceBatteryStatusCode.NOT_REPLACED);
		assertThat(device.getInvoiceNumber()).isEqualTo(42);
	}

	@Test
	void roundTripKeepsEveryColumn() {
		DeviceEntity entity = fullEntity();

		DeviceEntity mappedBack = mapper.toEntity(mapper.toDomain(entity));

		assertThat(mappedBack).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(entity);
	}

	@Test
	void deviceWithoutOptionalColumnsRoundTripsWithEmptyDefaults() {
		DeviceEntity entity = new DeviceEntity();
		entity.setId(8);
		entity.setModelId(2);
		entity.setBuyingDate(LocalDate.of(2026, 11, 2));

		Device device = mapper.toDomain(entity);

		assertThat(device.getHardwareConfig()).isEqualTo(HardwareConfig.none());
		assertThat(device.getDefectConfirmation()).isEqualTo(DefectConfirmation.UNKNOWN);
		assertThat(device.getUrl()).isNull();
		assertThat(device.getSerialNumber()).isNull();
		assertThat(device.getStatus()).isNull();
		assertThat(device.getPurchasePrice()).isNull();
		assertThat(device.getSellingDetails().getPrice()).isNull();
		assertThat(mapper.toEntity(device)).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(entity);
	}

	@Test
	void defectConfirmationIsStoredAsNullableBoolean() {
		DeviceEntity entity = fullEntity();

		entity.setReportedDefectConfirmed(true);
		assertThat(mapper.toEntity(mapper.toDomain(entity)).getReportedDefectConfirmed()).isTrue();

		entity.setReportedDefectConfirmed(false);
		assertThat(mapper.toEntity(mapper.toDomain(entity)).getReportedDefectConfirmed()).isFalse();

		entity.setReportedDefectConfirmed(null);
		assertThat(mapper.toEntity(mapper.toDomain(entity)).getReportedDefectConfirmed()).isNull();
	}

	@Test
	void statusGradeAndBatteryStatusRoundTrip() {
		DeviceStatusEntity status = statusEntity();
		DeviceGradeEntity grade = gradeEntity();
		DeviceBatteryStatusEntity batteryStatus = batteryStatusEntity();

		assertThat(mapper.toEntity(mapper.toDomain(status))).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(status);
		assertThat(mapper.toEntity(mapper.toDomain(grade))).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(grade);
		assertThat(mapper.toEntity(mapper.toDomain(batteryStatus))).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*")
			.isEqualTo(batteryStatus);
		assertThat(mapper.toEntity(mapper.toDomain(status.getDeviceStatusClassification())))
			.usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(status.getDeviceStatusClassification());
	}

	@Test
	void nullEntitiesAreMappedToNull() {
		assertThat(mapper.toDomain((DeviceEntity) null)).isNull();
		assertThat(mapper.toDomain((DeviceStatusEntity) null)).isNull();
		assertThat(mapper.toDomain((DeviceStatusClassificationEntity) null)).isNull();
		assertThat(mapper.toDomain((DeviceGradeEntity) null)).isNull();
		assertThat(mapper.toDomain((DeviceBatteryStatusEntity) null)).isNull();
		assertThat(mapper.toEntity((Device) null)).isNull();
	}

	@Test
	void valueObjectConvertersAreNullSafe() {
		assertThat(mapper.toMoney(null)).isNull();
		assertThat(mapper.toMoney(new BigDecimal("1.5"))).isEqualTo(Money.of("1.50"));
		assertThat(mapper.toBigDecimal(null)).isNull();
		assertThat(mapper.toBigDecimal(Money.of("2"))).isEqualByComparingTo("2");
		assertThat(mapper.modelIdToInteger(null)).isNull();
		assertThat(mapper.modelIdToInteger(ModelId.of(4))).isEqualTo(4);
		assertThat(mapper.businessPartnerIdToInteger(null)).isNull();
		assertThat(mapper.businessPartnerIdToInteger(BusinessPartnerId.of(5))).isEqualTo(5);
		assertThat(mapper.adUrlToString(null)).isNull();
		assertThat(mapper.serialNumberToString(null)).isNull();
		assertThat(mapper.toBoolean(null)).isNull();
		assertThat(mapper.toBoolean(DefectConfirmation.CONFIRMED)).isTrue();
	}
}