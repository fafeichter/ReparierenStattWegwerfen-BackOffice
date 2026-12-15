package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.grade;

import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceGradeUseCase {

	List<DeviceGradeItem> getAllGrades();

	void updateGrade(Integer deviceId, Integer newGradeId, UserDetails actor);
}