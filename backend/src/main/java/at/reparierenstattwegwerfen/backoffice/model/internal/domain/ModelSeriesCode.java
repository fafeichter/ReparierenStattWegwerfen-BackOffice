package at.reparierenstattwegwerfen.backoffice.model.internal.domain;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 16.12.2026
 */
public enum ModelSeriesCode {

	MACBOOK_AIR,
	MACBOOK_PRO,
	MACBOOK_NEO,
	IPAD_PRO,
	IPAD_AIR;

	public static final List<ModelSeriesCode> MACBOOKS = List.of(MACBOOK_AIR, MACBOOK_PRO, MACBOOK_NEO);
	public static final List<ModelSeriesCode> IPADS = List.of(IPAD_PRO, IPAD_AIR);
}