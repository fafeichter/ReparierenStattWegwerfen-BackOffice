package at.reparierenstattwegwerfen.backoffice.application.internal.application;

import at.reparierenstattwegwerfen.backoffice.application.internal.application.port.in.SystemInfoView;
import at.reparierenstattwegwerfen.backoffice.application.internal.application.port.in.SystemInfoUseCase;
import at.reparierenstattwegwerfen.backoffice.application.internal.application.port.out.SystemInfoPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author Fabian Feichter
 * @since 07.11.2026
 */
@Service
@RequiredArgsConstructor
public class SystemInfoService implements SystemInfoUseCase {

	private final SystemInfoPort systemInfoPort;

	@Override
	public SystemInfoView getSystemInfo() {
		return systemInfoPort.getSystemInfo();
	}

	@Override
	public Boolean isRunningOnProdDbAndData() {
		return systemInfoPort.isRunningOnProdDbAndData();
	}
}