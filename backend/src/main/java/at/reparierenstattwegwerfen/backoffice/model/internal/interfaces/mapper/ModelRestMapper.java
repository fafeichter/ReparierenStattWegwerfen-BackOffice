package at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.model.internal.application.model.ModelDetails;
import at.reparierenstattwegwerfen.backoffice.model.internal.application.resolution.ModelMatchDetails;
import at.reparierenstattwegwerfen.backoffice.model.internal.application.model.ModelSummary;
import at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.dtos.ModelDetailResponse;
import at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.dtos.ModelMatchResponse;
import at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.dtos.ModelResponse;
import at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Mapper
public interface ModelRestMapper {

	NamedIdResponse toResponse(NamedIdRef ref);

	List<NamedIdResponse> toNamedIdResponses(List<NamedIdRef> refs);

	ModelResponse toResponse(ModelSummary summary);

	List<ModelResponse> toModelResponses(List<ModelSummary> summaries);

	ModelDetailResponse toResponse(ModelDetails view);

	ModelDetailResponse.ColorResponse toResponse(ModelDetails.Color color);

	ModelDetailResponse.FeatureResponse toResponse(ModelDetails.Feature feature);

	ModelDetailResponse.SiliconResponse toResponse(ModelDetails.Silicon silicon);

	ModelDetailResponse.SizeResponse toResponse(ModelDetails.Size size);

	ModelMatchResponse toResponse(ModelMatchDetails view);
}