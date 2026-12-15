package at.reparierenstattwegwerfen.backoffice.device.internal.domain;

import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
public class HardwareChange {
	boolean appleSiliconChanged;
	boolean unifiedMemoryChanged;
	boolean storageChanged;
	boolean colorChanged;

	public boolean isAnyChanged() {
		return appleSiliconChanged || unifiedMemoryChanged || storageChanged || colorChanged;
	}
}