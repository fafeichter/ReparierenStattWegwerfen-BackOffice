package at.reparierenstattwegwerfen.backoffice.application.internal.application.port.out;

import at.reparierenstattwegwerfen.backoffice.application.internal.application.port.in.SystemInfoView;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface SystemInfoPort {

	SystemInfoView getSystemInfo();

	Boolean isRunningOnProdDbAndData();
}