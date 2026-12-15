package at.reparierenstattwegwerfen.backoffice;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEvent;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.assignableTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class ArchitectureTests {

	private static final String BASE_PACKAGE = "at.reparierenstattwegwerfen.backoffice";

	private static JavaClasses classes;

	@BeforeAll
	static void importClasses() {
		classes = new ClassFileImporter()
			.withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
			.importPackages(BASE_PACKAGE);
	}

	@Test
	void innerLayersDoNotDependOnInterfaces() {
		noClasses()
			.that().resideInAnyPackage("..internal.domain..", "..internal.application..", "..internal.infrastructure..")
			.should().dependOnClassesThat().resideInAPackage("..internal.interfaces..")
			.because("REST/WebSocket payload DTOs belong to the driving adapters only")
			.check(classes);
	}

	@Test
	void domainAndApplicationAreFreeOfTransportConcerns() {
		noClasses()
			.that().resideInAnyPackage("..internal.domain..", "..internal.application..")
			.should().dependOnClassesThat().resideInAnyPackage(
				"jakarta.validation..",
				"org.springframework.web..",
				"org.springframework.messaging..",
				"com.fasterxml.jackson..",
				"tools.jackson..",
				"io.swagger..")
			.because("validation, HTTP, STOMP and JSON mapping are adapter concerns")
			.check(classes);
	}

	@Test
	void interfacesOnlyUseApplicationLayerAndDomainEvents() {
		noClasses()
			.that().resideInAPackage("..internal.interfaces..")
			.should().dependOnClassesThat(
				resideInAPackage("..internal.domain..").and(not(assignableTo(ApplicationEvent.class))))
			.because("adapters talk to use cases; only domain events may be listened to directly")
			.check(classes);
	}

	@Test
	void interfacesDoNotDependOnInfrastructure() {
		noClasses()
			.that().resideInAPackage("..internal.interfaces..")
			.should().dependOnClassesThat().resideInAPackage("..internal.infrastructure..")
			.check(classes);
	}
}