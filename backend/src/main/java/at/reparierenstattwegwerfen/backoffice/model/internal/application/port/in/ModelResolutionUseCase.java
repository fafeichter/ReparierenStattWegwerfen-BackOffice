package at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface ModelResolutionUseCase {

	ModelMatchResult resolveModelFromAd(String adUrl);
}