package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Entity
@Table(name = "device_status")
@Getter
@Setter
public class DeviceStatusEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "device_status_id")
	private Integer id;

	@Column(name = "name")
	private String name;

	@Enumerated(EnumType.STRING)
	@Column(name = "code")
	private DeviceStatusCode code;

	@Column(name = "is_endstatus")
	private Boolean isEndstatus;

	@Column(name = "sort_order")
	private Integer sortOrder;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "device_status_classification_id")
	private DeviceStatusClassificationEntity deviceStatusClassification;
}