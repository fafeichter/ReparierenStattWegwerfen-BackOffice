package at.reparierenstattwegwerfen.backoffice.model;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
public interface ModelApi {

	NamedIdRef getModel(Integer modelId);

	String getTechnicalSpecsUrl(Integer modelId);

	String getModelNumber(Integer modelId);

	NamedIdRef getModelSeries(Integer modelId);
}