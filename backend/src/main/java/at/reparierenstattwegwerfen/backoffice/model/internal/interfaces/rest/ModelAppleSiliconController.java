package at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelAppleSiliconUseCase;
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
@RequestMapping("/api/models/{modelId}/apple-silicons")
@RequiredArgsConstructor
public class ModelAppleSiliconController {

	private final ModelAppleSiliconUseCase modelAppleSiliconUseCase;
	private final ModelRestMapper mapper;

	@GetMapping("/")
	public List<NamedIdResponse> getAllAppleSiliconsForModel(@PathVariable Integer modelId) {
		return mapper.toNamedIdResponses(modelAppleSiliconUseCase.getAllAppleSiliconsForModel(modelId));
	}
}