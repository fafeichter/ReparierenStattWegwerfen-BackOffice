package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Entity
@Table(name = "model_feature_category")
@Getter
@Setter
public class ModelFeatureCategoryEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "model_feature_category_id")
	private Integer id;

	@Column(name = "value")
	private String value;

	@Column(name = "sort_order")
	private Integer sortOrder;
}