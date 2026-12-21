package at.reparierenstattwegwerfen.backoffice.model.internal.application.resolution;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.extraction.ModelExtractionPort;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.extraction.ModelMatch;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class ModelResolutionServiceTests {

	private final ModelExtractionPort extractionPort = mock(ModelExtractionPort.class);
	private final ModelResolutionService service = new ModelResolutionService(extractionPort);

	@Test
	void turnsTheExtractedMatchIntoMatchDetails() {
		String adUrl = "https://www.willhaben.at/iad/object?adId=1";
		when(extractionPort.extractModelFromAd(adUrl)).thenReturn(ModelMatch.builder()
			.model(new NamedIdRef(2, "MacBook Pro"))
			.modelColor(new NamedIdRef(3, "Space Black"))
			.modelStorage(new NamedIdRef(4, "512 GB"))
			.modelAppleSilicon(new NamedIdRef(5, "M3 Pro"))
			.modelAppleSiliconUnifiedMemory(new NamedIdRef(6, "18 GB"))
			.batteryMaximumCapacity(88)
			.batteryCycleCount(150)
			.serialNumber("C02ABCDE1234")
			.reportedDefect("Display flickers")
			.sellerFirstName("Erika")
			.sellerLastName("Musterfrau")
			.confidence(90)
			.build());

		assertThat(service.resolveModelFromAd(adUrl)).isEqualTo(ModelMatchDetails.builder()
			.model(new NamedIdRef(2, "MacBook Pro"))
			.modelColor(new NamedIdRef(3, "Space Black"))
			.modelStorage(new NamedIdRef(4, "512 GB"))
			.modelAppleSilicon(new NamedIdRef(5, "M3 Pro"))
			.modelAppleSiliconUnifiedMemory(new NamedIdRef(6, "18 GB"))
			.batteryMaximumCapacity(88)
			.batteryCycleCount(150)
			.serialNumber("C02ABCDE1234")
			.reportedDefect("Display flickers")
			.sellerFirstName("Erika")
			.sellerLastName("Musterfrau")
			.confidence(90)
			.build());
	}
}