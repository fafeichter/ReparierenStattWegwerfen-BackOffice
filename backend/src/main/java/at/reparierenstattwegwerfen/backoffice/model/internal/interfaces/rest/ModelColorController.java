package at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelColorUseCase;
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
@RequestMapping("/api/models/{modelId}/colors")
@RequiredArgsConstructor
public class ModelColorController {

	private final ModelColorUseCase modelColorUseCase;
	private final ModelRestMapper mapper;

	@GetMapping("/")
	public List<NamedIdResponse> getColorsForModel(@PathVariable Integer modelId) {
		return mapper.toNamedIdResponses(modelColorUseCase.getColorsForModel(modelId));
	}
}