package at.reparierenstattwegwerfen.backoffice.model.internal.domain;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.12.2026
 */
public interface ModelFeatureRepository {

	List<ModelFeature> findByModel(Integer modelId);
}