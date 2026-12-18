package at.reparierenstattwegwerfen.backoffice.system.internal.application.systeminfo;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface SystemInfoUseCase {

	SystemInfoDetails getSystemInfo();

	Boolean isRunningOnProdDbAndData();
}