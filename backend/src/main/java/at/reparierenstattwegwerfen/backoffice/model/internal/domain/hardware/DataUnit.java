package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
public enum DataUnit {

	BYTES("B"),
	KILOBYTES("KB"),
	MEGABYTES("MB"),
	GIGABYTES("GB"),
	TERABYTES("TB");

	private final String suffix;

	DataUnit(String suffix) {
		this.suffix = suffix;
	}

	public static String describe(Short size, DataUnit unit) {
		return size + " " + (unit == GIGABYTES ? "GB" : "TB");
	}

	public static DataUnit fromSuffix(String suffix) {
		for (DataUnit candidate : values()) {
			if (candidate.suffix.equals(suffix)) {
				return candidate;
			}
		}

		throw new IllegalArgumentException("Unsupported data unit suffix '" + suffix + "'");
	}
}