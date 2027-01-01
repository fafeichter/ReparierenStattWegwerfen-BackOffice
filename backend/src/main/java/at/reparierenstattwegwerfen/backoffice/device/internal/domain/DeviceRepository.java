package at.reparierenstattwegwerfen.backoffice.device.internal.domain;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceDefects;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.HardwareConfig;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.SerialNumber;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.SellingAccessories;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageResult;

import java.time.LocalDate;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
public interface DeviceRepository {

	Device getById(DeviceId deviceId);

	HardwareConfig getHardwareConfig(DeviceId deviceId);

	SerialNumber getSerialNumber(DeviceId deviceId);

	BatteryHealth getBatteryHealth(DeviceId deviceId);

	Integer getBatteryStatusId(DeviceId deviceId);

	Integer getGradeId(DeviceId deviceId);

	Integer getStatusId(DeviceId deviceId);

	DeviceDefects getDefects(DeviceId deviceId);

	SellingAccessories getSellingAccessories(DeviceId deviceId);

	BusinessPartnerId getBuyerId(DeviceId deviceId);

	Device save(Device device);

	List<Device> findAllBySeller(BusinessPartnerId sellerBusinessPartnerId);

	List<Device> findAllByBuyer(BusinessPartnerId buyerBusinessPartnerId);

	List<Device> findAllOrdered();

	List<Device> findAllToFinish();

	List<Device> findAllOfferedForSale();

	List<DeviceId> findIdsToArchive(LocalDate soldBefore);

	PageResult<Device> search(PageQuery page, Boolean includeInactiveDevices);

	List<DeviceId> findIdsBySerialNumber(String serialNumber);

	List<DeviceId> findIdsByUrl(String deviceUrl);
}