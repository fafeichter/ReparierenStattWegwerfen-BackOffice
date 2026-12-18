/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@ApplicationModule(displayName = "Business Partner", allowedDependencies = {
	"sharedkernel",
	"crossdomainevents",
	"promptengine",
	"springsupport"
})
package at.reparierenstattwegwerfen.backoffice.businesspartner;

import org.springframework.modulith.ApplicationModule;