package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Entity
@Table(name = "device_battery_status")
@Getter
@Setter
public class DeviceBatteryStatusEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "device_battery_status_id")
	private Integer id;

	@Column(name = "name")
	private String name;

	@Enumerated(EnumType.STRING)
	@Column(name = "code")
	private DeviceBatteryStatusCode code;

	@Column(name = "sort_order")
	private Integer sortOrder;
}