package at.reparierenstattwegwerfen.backoffice.model.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelView;
import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelMatchView;
import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelSummary;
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

	ModelDetailResponse toResponse(ModelView view);

	ModelDetailResponse.ColorResponse toResponse(ModelView.Color color);

	ModelDetailResponse.FeatureResponse toResponse(ModelView.Feature feature);

	ModelDetailResponse.SiliconResponse toResponse(ModelView.Silicon silicon);

	ModelDetailResponse.SizeResponse toResponse(ModelView.Size size);

	ModelMatchResponse toResponse(ModelMatchView view);
}