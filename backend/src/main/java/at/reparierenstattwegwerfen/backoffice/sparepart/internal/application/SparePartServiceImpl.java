package at.reparierenstattwegwerfen.backoffice.sparepart.internal.application;

import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import at.reparierenstattwegwerfen.backoffice.sparepart.SparePartService;
import at.reparierenstattwegwerfen.backoffice.sparepart.internal.domain.SparePartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Service
@RequiredArgsConstructor
public class SparePartServiceImpl implements SparePartService {

	private final SparePartRepository sparePartRepository;

	@Transactional(readOnly = true)
	@Override
	public NamedIdRef getSparePartById(Integer sparePartId) {
		return NamedIdRef.from(sparePartRepository.getSparePartById(sparePartId));
	}

	@Transactional(readOnly = true)
	@Override
	public List<NamedIdRef> getSparePartsForModelSeriesExcluding(Integer modelSeriesId, Set<Integer> excludeIds) {
		return sparePartRepository.getSparePartsForModelSeriesExcluding(modelSeriesId, excludeIds)
			.stream()
			.map(NamedIdRef::from)
			.toList();
	}
}