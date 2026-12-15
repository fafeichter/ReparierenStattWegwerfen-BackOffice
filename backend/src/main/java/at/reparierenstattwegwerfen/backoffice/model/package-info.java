/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@ApplicationModule(displayName = "Model", allowedDependencies = {
	"sharedkernel",
	"promptengine",
	"sharedapi",
	"databasemetrics"
})
package at.reparierenstattwegwerfen.backoffice.model;

import org.springframework.modulith.ApplicationModule;