package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Entity
@Table(name = "device_installed_spare_part")
@Getter
@Setter
public class DeviceInstalledSparePartEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "device_installed_spare_part_id")
	private Integer id;

	@Column(name = "device_id")
	private Integer deviceId;

	@Column(name = "spare_part_id")
	private Integer sparePartId;

	@Column(name = "price_netto", precision = 10, scale = 2)
	private BigDecimal priceNetto;

	@Column(name = "date")
	private LocalDateTime date;
}