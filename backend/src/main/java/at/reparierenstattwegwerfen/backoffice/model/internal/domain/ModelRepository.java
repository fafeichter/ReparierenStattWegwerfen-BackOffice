package at.reparierenstattwegwerfen.backoffice.model.internal.domain;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
public interface ModelRepository {

	Model getModelById(Integer modelId);

	String getTechnicalSpecsUrlByModelId(Integer modelId);

	String getModelNumberByModelId(Integer modelId);

	ModelSeries getModelSeriesByModelId(Integer modelId);

	List<Model> findAllMacBooks();

	List<Model> findAllIPads();
}