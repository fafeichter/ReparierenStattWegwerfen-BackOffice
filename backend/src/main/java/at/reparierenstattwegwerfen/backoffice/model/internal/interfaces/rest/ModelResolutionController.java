package at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelResolutionUseCase;
import at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.dtos.ModelMatchResponse;
import at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.mapper.ModelRestMapper;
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

	private final ModelResolutionUseCase modelResolutionUseCase;
	private final ModelRestMapper mapper;

	@GetMapping("/")
	public ModelMatchResponse resolveModelDetailsFromAd(@RequestParam("adUrl") String adUrl) {
		return mapper.toResponse(modelResolutionUseCase.resolveModelFromAd(adUrl));
	}
}