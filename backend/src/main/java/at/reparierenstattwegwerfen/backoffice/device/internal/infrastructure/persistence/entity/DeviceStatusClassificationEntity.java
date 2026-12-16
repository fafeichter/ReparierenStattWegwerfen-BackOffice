package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusClassificationCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Entity
@Table(name = "device_status_classification")
@Getter
@Setter
public class DeviceStatusClassificationEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "device_status_classification_id")
	private Integer id;

	@Column(name = "name")
	private String name;

	@Enumerated(EnumType.STRING)
	@Column(name = "code")
	private DeviceStatusClassificationCode code;
}