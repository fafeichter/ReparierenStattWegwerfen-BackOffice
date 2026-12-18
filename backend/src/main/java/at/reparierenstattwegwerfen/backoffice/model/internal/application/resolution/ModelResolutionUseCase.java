package at.reparierenstattwegwerfen.backoffice.model.internal.application.resolution;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface ModelResolutionUseCase {

	ModelMatchDetails resolveModelFromAd(String adUrl);
}