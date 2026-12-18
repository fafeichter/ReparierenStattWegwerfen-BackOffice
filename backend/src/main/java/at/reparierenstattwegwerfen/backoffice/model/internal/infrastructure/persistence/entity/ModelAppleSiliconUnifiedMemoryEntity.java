package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.DataUnit;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Entity
@Table(name = "model_apple_silicon_unified_memory")
@Getter
@Setter
public class ModelAppleSiliconUnifiedMemoryEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "model_apple_silicon_unified_memory_id")
	private Integer id;

	@Column(name = "size")
	private Short size;

	@Column(name = "unit")
	@Convert(converter = DataUnitConverter.class)
	private DataUnit unit;

	@Column(name = "sort_order")
	private Integer sortOrder;
}