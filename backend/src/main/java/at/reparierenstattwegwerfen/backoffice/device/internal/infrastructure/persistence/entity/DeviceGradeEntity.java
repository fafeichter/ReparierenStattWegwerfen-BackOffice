package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Entity
@Table(name = "device_grade")
@Getter
@Setter
public class DeviceGradeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "device_grade_id")
	private Integer id;

	@Column(name = "tier")
	private String tier;

	@Column(name = "description")
	private String description;

	@Column(name = "sort_order")
	private Integer sortOrder;
}