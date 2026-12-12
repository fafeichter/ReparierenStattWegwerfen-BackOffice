package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelFeature;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.12.2026
 */
public interface ModelFeatureRepository {

	List<ModelFeature> getFeaturesForModel(Integer modelId);
}