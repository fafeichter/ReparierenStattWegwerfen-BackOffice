package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.DataUnit;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Entity
@Table(name = "model_storage")
@Getter
@Setter
public class ModelStorageEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "model_storage_id")
	private Integer id;

	@Column(name = "size")
	private Short size;

	@Column(name = "unit")
	@Convert(converter = DataUnitConverter.class)
	private DataUnit unit;

	@Column(name = "sort_order")
	private Integer sortOrder;
}