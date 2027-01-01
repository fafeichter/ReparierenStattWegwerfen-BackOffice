package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DefectConfirmation;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceDefects;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.HardwareConfig;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.SerialNumber;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.SellingAccessories;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceBatteryStatusEntity;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceEntity;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceGradeEntity;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceStatusEntity;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper.DevicePersistenceMapperImpl;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 31.12.2026
 */
class DeviceRepositoryAdapterTests {

	private static final DeviceId DEVICE_ID = DeviceId.of(7);

	private final SpringDataDeviceRepository jpaRepository = mock(SpringDataDeviceRepository.class);
	private final DeviceRepositoryAdapter adapter =
		new DeviceRepositoryAdapter(jpaRepository, new DevicePersistenceMapperImpl());
	private final DeviceEntity entity = spy(new DeviceEntity());
	private final DeviceStatusEntity status = mock(DeviceStatusEntity.class);
	private final DeviceGradeEntity grade = mock(DeviceGradeEntity.class);
	private final DeviceBatteryStatusEntity batteryStatus = mock(DeviceBatteryStatusEntity.class);

	@BeforeEach
	void setUp() {
		entity.setModelAppleSiliconId(11);
		entity.setModelAppleSiliconUnifiedMemoryId(12);
		entity.setModelStorageId(13);
		entity.setModelColorId(14);
		entity.setSerialNumber("C02ABCDE1234");
		entity.setBatteryMaximumCapacity(88);
		entity.setBatteryCycleCount(150);
		entity.setReportedDefect("Display flickers");
		entity.setReportedDefectConfirmed(false);
		entity.setCorrectedDefect("Loose cable");
		entity.setSellingAccessoryCharger(true);
		entity.setSellingAccessoryChargingCable(false);
		entity.setBuyerBusinessPartnerId(22);
		entity.setStatus(status);
		entity.setGrade(grade);
		entity.setBatteryStatus(batteryStatus);
		when(status.getId()).thenReturn(3);
		when(grade.getId()).thenReturn(1);
		when(batteryStatus.getId()).thenReturn(2);
		when(jpaRepository.findById(7)).thenReturn(Optional.of(entity));
	}

	@Test
	void readsPlainValuesWithoutTouchingTheLazyRelations() {
		assertThat(adapter.getHardwareConfig(DEVICE_ID)).isEqualTo(new HardwareConfig(11, 12, 13, 14));
		assertThat(adapter.getSerialNumber(DEVICE_ID)).isEqualTo(SerialNumber.of("C02ABCDE1234"));
		assertThat(adapter.getBatteryHealth(DEVICE_ID)).isEqualTo(new BatteryHealth(88, 150));
		assertThat(adapter.getDefects(DEVICE_ID))
			.isEqualTo(new DeviceDefects("Display flickers", DefectConfirmation.NOT_CONFIRMED, "Loose cable"));
		assertThat(adapter.getSellingAccessories(DEVICE_ID)).isEqualTo(new SellingAccessories(true, false, null));
		assertThat(adapter.getBuyerId(DEVICE_ID)).isEqualTo(BusinessPartnerId.of(22));

		verify(entity, never()).getStatus();
		verify(entity, never()).getGrade();
		verify(entity, never()).getBatteryStatus();
	}

	@Test
	void readsOnlyTheIdsOfTheLazyRelations() {
		assertThat(adapter.getStatusId(DEVICE_ID)).isEqualTo(3);
		assertThat(adapter.getGradeId(DEVICE_ID)).isEqualTo(1);
		assertThat(adapter.getBatteryStatusId(DEVICE_ID)).isEqualTo(2);

		verify(status).getId();
		verify(grade).getId();
		verify(batteryStatus).getId();
		verifyNoMoreInteractions(status, grade, batteryStatus);
	}

	@Test
	void returnsNoValuesWhenNoneAreSet() {
		entity.setSerialNumber(null);
		entity.setGrade(null);
		entity.setBatteryStatus(null);
		entity.setBuyerBusinessPartnerId(null);

		assertThat(adapter.getSerialNumber(DEVICE_ID)).isNull();
		assertThat(adapter.getGradeId(DEVICE_ID)).isNull();
		assertThat(adapter.getBatteryStatusId(DEVICE_ID)).isNull();
		assertThat(adapter.getBuyerId(DEVICE_ID)).isNull();
	}

	@Test
	void failsForAnUnknownDevice() {
		assertThatThrownBy(() -> adapter.getHardwareConfig(DeviceId.of(99)))
			.isInstanceOf(EntityNotFoundException.class);
	}
}