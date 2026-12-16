package at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.systeminfo.SystemInfoUseCase;
import at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.dtos.SystemInfoResponse;
import at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.mapper.SystemInfoRestMapper;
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

	@GetMapping
	public SystemInfoResponse getSystemInfo() {
		return mapper.toResponse(systemInfoUseCase.getSystemInfo());
	}

	@GetMapping("/production-data")
	public Boolean isRunningOnProdDbAndData() {
		return systemInfoUseCase.isRunningOnProdDbAndData();
	}
}