package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelSeriesCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Entity
@Table(name = "model_series")
@Getter
@Setter
public class ModelSeriesEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "model_series_id")
	private Integer id;

	@Enumerated(EnumType.STRING)
	@Column(name = "code")
	private ModelSeriesCode code;

	@Column(name = "name")
	private String name;

	@Column(name = "sort_order")
	private Integer sortOrder;
}