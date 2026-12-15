package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.grade;


import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceGradeUseCase {

	List<DeviceGradeSummary> getAllGrades();

	void updateGrade(Integer deviceId, Integer newGradeId, Actor actor);
}