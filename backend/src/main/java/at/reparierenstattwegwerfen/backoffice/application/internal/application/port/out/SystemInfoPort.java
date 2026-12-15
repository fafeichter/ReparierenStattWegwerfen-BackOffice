package at.reparierenstattwegwerfen.backoffice.application.internal.application.port.out;

import at.reparierenstattwegwerfen.backoffice.application.internal.application.port.in.SystemInfo;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface SystemInfoPort {

	SystemInfo getSystemInfo();

	Boolean isRunningOnProdDbAndData();
}