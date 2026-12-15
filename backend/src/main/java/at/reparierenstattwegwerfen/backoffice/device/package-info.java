/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@ApplicationModule(displayName = "Device", allowedDependencies = {
	"sharedkernel",
	"model",
	"businesspartner",
	"sparepart",
	"accounting",
	"crossdomainevent",
	"sharedapi",
	"databasemetrics"
})
package at.reparierenstattwegwerfen.backoffice.device;

import org.springframework.modulith.ApplicationModule;