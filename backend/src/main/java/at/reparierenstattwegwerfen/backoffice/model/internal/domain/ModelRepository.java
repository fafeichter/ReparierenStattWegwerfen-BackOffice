package at.reparierenstattwegwerfen.backoffice.model.internal.domain;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
public interface ModelRepository {

	Model getById(Integer modelId);

	String getTechnicalSpecsUrl(Integer modelId);

	String getModelNumber(Integer modelId);

	ModelSeries getSeries(Integer modelId);

	List<Model> findAllMacBooks();

	List<Model> findAllIPads();
}