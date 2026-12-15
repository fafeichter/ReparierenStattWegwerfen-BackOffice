package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Mapper
public interface NamedIdRestMapper {

	NamedIdResponse toResponse(NamedIdRef ref);

	List<NamedIdResponse> toResponses(List<NamedIdRef> refs);
}