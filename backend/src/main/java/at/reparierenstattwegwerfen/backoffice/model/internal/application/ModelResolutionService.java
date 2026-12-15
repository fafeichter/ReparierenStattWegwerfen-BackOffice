package at.reparierenstattwegwerfen.backoffice.model.internal.application;

import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelMatchResult;
import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelResolutionUseCase;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.extraction.ModelExtractionPort;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.extraction.ModelMatch;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
@Service
@RequiredArgsConstructor
public class ModelResolutionService implements ModelResolutionUseCase {

	private final ModelExtractionPort modelExtractionPort;

	@Override
	public ModelMatchResult resolveModelFromAd(String adUrl) {
		ModelMatch match = modelExtractionPort.extractModelFromAd(adUrl);

		return ModelMatchResult.builder()
			.model(match.getModel())
			.modelColor(match.getModelColor())
			.modelStorage(match.getModelStorage())
			.modelAppleSilicon(match.getModelAppleSilicon())
			.modelAppleSiliconUnifiedMemory(match.getModelAppleSiliconUnifiedMemory())
			.batteryMaximumCapacity(match.getBatteryMaximumCapacity())
			.batteryCycleCount(match.getBatteryCycleCount())
			.serialNumber(match.getSerialNumber())
			.reportedDefect(match.getReportedDefect())
			.sellerFirstName(match.getSellerFirstName())
			.sellerLastName(match.getSellerLastName())
			.confidence(match.getConfidence())
			.build();
	}
}