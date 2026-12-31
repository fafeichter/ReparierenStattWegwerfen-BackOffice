package at.reparierenstattwegwerfen.backoffice.device.internal.application.grade;


import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceGradeUseCase {

	List<DeviceGradeSummary> getAllGrades();

	NamedIdRef getGrade(Integer deviceId);

	void updateGrade(Integer deviceId, Integer newGradeId, Actor actor);
}