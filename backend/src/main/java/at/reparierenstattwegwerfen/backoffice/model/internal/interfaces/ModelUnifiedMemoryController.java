package at.reparierenstattwegwerfen.backoffice.model.internal.interfaces;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelUnifiedMemoryService;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 09.07.2026
 */
@RestController
@RequestMapping("/api/models/{modelId}/")
@RequiredArgsConstructor
public class ModelUnifiedMemoryController {

	private final ModelUnifiedMemoryService modelUnifiedMemoryService;

	@GetMapping("/{appleSiliconId}/unified-memory/")
	public List<NamedIdDto> getUnifiedMemoriesForModelAndAppleSilicon(@PathVariable Integer modelId,
																	  @PathVariable Integer appleSiliconId) {
		return modelUnifiedMemoryService.getUnifiedMemoriesForModelAndAppleSilicon(modelId, appleSiliconId);
	}
}