package at.reparierenstattwegwerfen.backoffice.application.internal.application.port.in;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface SystemInfoUseCase {

	SystemInfoView getSystemInfo();

	Boolean isRunningOnProdDbAndData();
}