package at.reparierenstattwegwerfen.backoffice.sparepart;

import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;

import java.util.List;
import java.util.Set;

/**
 * @author Fabian Feichter
 * @since 23.09.2026
 */
public interface SparePartService {

	NamedIdRef getSparePartById(Integer sparePartId);

	List<NamedIdRef> getSparePartsForModelSeriesExcluding(Integer modelSeriesId, Set<Integer> excludeIds);
}