package at.reparierenstattwegwerfen.backoffice.system.internal.application.info;


/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface SystemInfoPort {

	SystemInfoDetails getSystemInfo();

	Boolean isRunningOnProdDbAndData();
}