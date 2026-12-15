package at.reparierenstattwegwerfen.backoffice.application.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.application.internal.application.port.in.SystemInfoUseCase;
import at.reparierenstattwegwerfen.backoffice.application.internal.interfaces.dtos.SystemInfoResponse;
import at.reparierenstattwegwerfen.backoffice.application.internal.interfaces.mapper.SystemInfoRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Fabian Feichter
 * @since 22.09.2026
 */
@RestController
@RequestMapping("/api/system-info")
@RequiredArgsConstructor
public class SystemInfoController {

	private final SystemInfoUseCase systemInfoUseCase;
	private final SystemInfoRestMapper mapper;

	@GetMapping("/")
	public SystemInfoResponse getSystemInfo() {
		return mapper.toResponse(systemInfoUseCase.getSystemInfo());
	}

	@GetMapping("/is-running-on-prod-db-and-data")
	public Boolean isRunningOnProdDbAndData() {
		return systemInfoUseCase.isRunningOnProdDbAndData();
	}
}