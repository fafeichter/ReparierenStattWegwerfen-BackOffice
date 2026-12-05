package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.mapper;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.extraction.ModelMatch;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.model.ModelMatchLlmResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Optional;

/**
 *
 * @author Fabian Feichter
 * @since 04.12.2026
 */
@Mapper(uses = ModelMatchReferenceResolver.class)
public interface ModelMatchMapper {

	@Mapping(target = "model", source = "modelId", qualifiedByName = "model")
	@Mapping(target = "modelColor", source = "modelColorId", qualifiedByName = "color")
	@Mapping(target = "modelStorage", source = "modelStorageId", qualifiedByName = "storage")
	@Mapping(target = "modelAppleSilicon", source = "modelAppleSiliconId", qualifiedByName = "silicon")
	@Mapping(target = "modelAppleSiliconUnifiedMemory", source = "modelAppleSiliconUnifiedMemoryId", qualifiedByName = "memory")
	@Mapping(target = "sellerFirstName", source = "sellerFirstName", qualifiedByName = "orNotAvailable")
	@Mapping(target = "sellerLastName", source = "sellerLastName", qualifiedByName = "orNotAvailable")
	@Mapping(target = "reportedDefect", source = "reportedDefect", qualifiedByName = "orNotAvailable")
	ModelMatch toDomain(ModelMatchLlmResponse response);

	@Named("orNotAvailable")
	default String orNotAvailable(Optional<String> value) {
		return value.isEmpty() ? "N/A" : value.orElse("N/A");
	}

	default <T> T unwrap(Optional<T> value) {
		return value.orElse(null);
	}
}