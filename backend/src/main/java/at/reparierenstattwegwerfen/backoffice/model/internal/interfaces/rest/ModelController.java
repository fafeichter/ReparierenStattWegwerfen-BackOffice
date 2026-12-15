package at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelUseCase;
import at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.dtos.ModelDetailResponse;
import at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.dtos.ModelResponse;
import at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.mapper.ModelRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 09.06.2026
 */
@RestController
@RequestMapping("/api/models")
@RequiredArgsConstructor
public class ModelController {

	private final ModelUseCase modelUseCase;
	private final ModelRestMapper mapper;

	@GetMapping("/{modelId}")
	public ModelDetailResponse getModelDetails(@PathVariable Integer modelId) {
		return mapper.toResponse(modelUseCase.getModelDetails(modelId));
	}

	@GetMapping("/macbooks")
	public List<ModelResponse> getAllMacBooks() {
		return mapper.toModelResponses(modelUseCase.getAllMacBooks());
	}

	@GetMapping("/ipads")
	public List<ModelResponse> getAllIPads() {
		return mapper.toModelResponses(modelUseCase.getAllIPads());
	}
}