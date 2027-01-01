package at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects;

import lombok.Value;

import java.util.Objects;

/**
 * @author Fabian Feichter
 * @since 01.01.2027
 */
@Value
public class DeviceDefects {

	String reportedDefect;
	DefectConfirmation confirmation;
	String correctedDefect;

	public DeviceDefects(String reportedDefect, DefectConfirmation confirmation, String correctedDefect) {
		this.reportedDefect = reportedDefect;
		this.confirmation = confirmation != null ? confirmation : DefectConfirmation.UNKNOWN;
		this.correctedDefect = correctedDefect;
	}

	public static DeviceDefects none() {
		return new DeviceDefects(null, DefectConfirmation.UNKNOWN, null);
	}

	public static DeviceDefects reported(String reportedDefect) {
		Objects.requireNonNull(reportedDefect, "reportedDefect must not be null");

		return new DeviceDefects(reportedDefect, DefectConfirmation.UNKNOWN, null);
	}

	public DeviceDefects confirm() {
		return new DeviceDefects(reportedDefect, DefectConfirmation.CONFIRMED, null);
	}

	public DeviceDefects update(String newReportedDefect, String newCorrectedDefect) {
		Objects.requireNonNull(newReportedDefect, "reportedDefect must not be null");
		String normalizedCorrectedDefect = newCorrectedDefect == null || newCorrectedDefect.isBlank()
			? null : newCorrectedDefect;
		DeviceDefects updated = new DeviceDefects(newReportedDefect, confirmation, correctedDefect);

		if (Objects.equals(normalizedCorrectedDefect, correctedDefect)) {
			return updated;
		}

		return normalizedCorrectedDefect == null ? updated.confirm() : updated.correct(normalizedCorrectedDefect);
	}

	public boolean hasSameReportedDefectAs(DeviceDefects other) {
		return Objects.equals(reportedDefect, other.reportedDefect);
	}

	public boolean hasSameCorrectedDefectAs(DeviceDefects other) {
		return Objects.equals(correctedDefect, other.correctedDefect);
	}

	private DeviceDefects correct(String newCorrectedDefect) {
		return new DeviceDefects(reportedDefect, DefectConfirmation.NOT_CONFIRMED, newCorrectedDefect);
	}
}