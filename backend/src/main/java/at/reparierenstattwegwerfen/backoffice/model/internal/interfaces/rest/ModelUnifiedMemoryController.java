package at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.model.internal.application.unifiedmemory.ModelUnifiedMemoryUseCase;
import at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.mapper.ModelRestMapper;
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
@RequestMapping("/api/models/{modelId}/apple-silicons/{appleSiliconId}/unified-memories")
@RequiredArgsConstructor
public class ModelUnifiedMemoryController {

	private final ModelUnifiedMemoryUseCase modelUnifiedMemoryUseCase;
	private final ModelRestMapper mapper;

	@GetMapping
	public List<NamedIdResponse> getUnifiedMemoriesForModelAndAppleSilicon(@PathVariable Integer modelId,
																		   @PathVariable Integer appleSiliconId) {
		return mapper.toNamedIdResponses(
			modelUnifiedMemoryUseCase.getUnifiedMemoriesForModelAndAppleSilicon(modelId, appleSiliconId));
	}
}