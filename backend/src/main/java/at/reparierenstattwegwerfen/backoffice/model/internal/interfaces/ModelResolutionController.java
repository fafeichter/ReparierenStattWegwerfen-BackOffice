package at.reparierenstattwegwerfen.backoffice.model.internal.interfaces;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.extraction.ModelExtractionService;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.extraction.ModelMatch;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
@RestController
@RequestMapping("/api/models/resolve")
@RequiredArgsConstructor
public class ModelResolutionController {

	private final ModelExtractionService modelResolutionService;

	@GetMapping("/")
	public ModelMatch resolveModelDetailsFromAd(@RequestParam("adUrl") String adUrl) {
		return modelResolutionService.extractModelFromAd(adUrl);
	}
}