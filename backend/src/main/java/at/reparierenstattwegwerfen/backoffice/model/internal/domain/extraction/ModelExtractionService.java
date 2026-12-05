package at.reparierenstattwegwerfen.backoffice.model.internal.domain.extraction;

/**
 * @author Fabian Feichter
 * @since 04.12.2026
 */
public interface ModelExtractionService {

	ModelMatch extractModelFromAd(String adUrl);
}