/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@ApplicationModule(displayName = "Device", allowedDependencies = {"shared", "model", "businesspartner", "sparepart", "accounting", "event", "databasemetrics"})
package at.reparierenstattwegwerfen.backoffice.device;

import org.springframework.modulith.ApplicationModule;