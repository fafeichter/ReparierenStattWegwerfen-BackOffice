package at.reparierenstattwegwerfen.backoffice.system.internal.application.systeminfo;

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
	public SystemInfoDetails getSystemInfo() {
		return systemInfoPort.getSystemInfo();
	}

	@Override
	public Boolean isRunningOnProdDbAndData() {
		return systemInfoPort.isRunningOnProdDbAndData();
	}
}