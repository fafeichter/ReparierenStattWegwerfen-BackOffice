package at.reparierenstattwegwerfen.backoffice.model;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.ModelId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
public interface ModelApi {

	NamedIdRef getModel(ModelId modelId);

	String getTechnicalSpecsUrl(ModelId modelId);

	String getModelNumber(ModelId modelId);

	NamedIdRef getModelSeries(ModelId modelId);
}