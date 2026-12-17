package at.reparierenstattwegwerfen.backoffice;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mapstruct.Mapper;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.repository.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaCall.Predicates.target;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.*;
import static com.tngtech.archunit.core.domain.JavaModifier.ABSTRACT;
import static com.tngtech.archunit.core.domain.properties.HasName.Predicates.name;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class ArchitectureTests {

	private static final String BASE_PACKAGE = "at.reparierenstattwegwerfen.backoffice";

	private static final String[] MODULE_ROOT_PACKAGES = {
		BASE_PACKAGE + ".accounting",
		BASE_PACKAGE + ".businesspartner",
		BASE_PACKAGE + ".device",
		BASE_PACKAGE + ".model",
		BASE_PACKAGE + ".sparepart",
		BASE_PACKAGE + ".system"
	};

	private static JavaClasses classes;
	private static JavaClasses testClasses;

	@BeforeAll
	static void importClasses() {
		classes = new ClassFileImporter()
			.withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
			.withImportOption(location -> !location.contains("$$"))
			.importPackages(BASE_PACKAGE);
		testClasses = new ClassFileImporter()
			.withImportOption(ImportOption.Predefined.ONLY_INCLUDE_TESTS)
			.withImportOption(location -> !location.contains("$$"))
			.importPackages(BASE_PACKAGE);
	}

	private static DescribedPredicate<JavaClass> containTestMethods() {
		return DescribedPredicate.describe("contain test methods", javaClass -> javaClass.getAllMethods()
			.stream()
			.anyMatch(method -> method.isAnnotatedWith(Test.class)));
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
	void domainIsFreeOfFrameworks() {
		noClasses()
			.that().resideInAPackage("..internal.domain..")
			.should().dependOnClassesThat().resideInAnyPackage(
				"org.springframework..",
				"jakarta..",
				"com.fasterxml.jackson..",
				"tools.jackson..",
				"io.swagger..")
			.because("the domain model only depends on the JDK, Lombok and the shared kernel")
			.check(classes);
	}

	@Test
	void applicationIsFreeOfTransportConcerns() {
		noClasses()
			.that().resideInAPackage("..internal.application..")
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
	void applicationDoesNotDependOnInfrastructure() {
		noClasses()
			.that().resideInAPackage("..internal.application..")
			.should().dependOnClassesThat().resideInAPackage("..internal.infrastructure..")
			.check(classes);
	}

	@Test
	void interfacesOnlyUseApplicationLayerAndDomainEvents() {
		noClasses()
			.that().resideInAPackage("..internal.interfaces..")
			.should().dependOnClassesThat(
				resideInAPackage("..internal.domain..").and(not(assignableTo(DomainEvent.class))))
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

	@Test
	void controllersDoNotDependOnServices() {
		noClasses()
			.that().areAnnotatedWith(RestController.class)
			.should().dependOnClassesThat().areAnnotatedWith(Service.class)
			.because("controllers depend on use case interfaces")
			.check(classes);
	}

	@Test
	void noImplSuffix() {
		noClasses()
			.that().haveSimpleNameNotEndingWith("MapperImpl")
			.should().haveSimpleNameEndingWith("Impl")
			.because("implementations are named after what they do")
			.check(classes);
	}

	@Test
	void domainClassesHaveNoPublicSetters() {
		noMethods()
			.that().areDeclaredInClassesThat().resideInAPackage("..internal.domain..")
			.and().haveNameMatching("set[A-Z].*")
			.should().bePublic()
			.because("aggregates change state through intention-revealing methods")
			.allowEmptyShould(true)
			.check(classes);
	}

	@Test
	void reconstitutionIsReservedForInfrastructure() {
		noClasses()
			.that().resideOutsideOfPackages("..infrastructure..", "..internal.domain..")
			.should().callMethodWhere(target(name("reconstitute")))
			.because("only persistence adapters rebuild aggregates from stored state")
			.check(classes);
	}

	@Test
	void versionRestorationIsReservedForInfrastructure() {
		noClasses()
			.that().resideOutsideOfPackages("..infrastructure..", "..internal.domain..")
			.should().callMethodWhere(target(name("restoreVersion")))
			.because("only persistence adapters hand the stored version back to aggregates")
			.check(classes);
		noClasses()
			.that().resideOutsideOfPackages("..infrastructure..", "..internal.domain..")
			.should().callMethodWhere(target(name("restorePersistedAddress")))
			.because("only persistence adapters hand generated address ids back to aggregates")
			.check(classes);
	}

	@Test
	void restControllersAreNamedController() {
		classes()
			.that().areAnnotatedWith(RestController.class)
			.should().haveSimpleNameEndingWith("Controller")
			.check(classes);
	}

	@Test
	void servicesAreNamedService() {
		classes()
			.that().areAnnotatedWith(Service.class)
			.should().haveSimpleNameEndingWith("Service")
			.check(classes);
	}

	@Test
	void jpaEntitiesLiveInPersistenceEntityPackages() {
		classes()
			.that().areAnnotatedWith(Entity.class)
			.should().resideInAPackage("..persistence.entity..")
			.andShould().haveSimpleNameEndingWith("Entity")
			.check(classes);
	}

	@Test
	void persistenceAdaptersMappersAndRepositoriesFollowNaming() {
		classes()
			.that().resideInAPackage("..persistence.adapter..")
			.should().haveSimpleNameEndingWith("Adapter")
			.check(classes);
		classes()
			.that().resideInAPackage("..persistence.mapper..")
			.and().haveSimpleNameNotEndingWith("MapperImpl")
			.should().haveSimpleNameEndingWith("Mapper")
			.check(classes);
		classes()
			.that().resideInAPackage("..persistence.repository..")
			.should().haveSimpleNameStartingWith("SpringData")
			.check(classes);
	}

	@Test
	void springDataRepositoriesAreNamedSpringData() {
		classes()
			.that().areInterfaces()
			.and().areAssignableTo(Repository.class)
			.should().haveSimpleNameStartingWith("SpringData")
			.andShould().haveSimpleNameEndingWith("Repository")
			.andShould().resideInAPackage("..persistence.repository..")
			.check(classes);
		classes()
			.that().resideInAPackage("..persistence.repository..")
			.should().beInterfaces()
			.check(classes);
	}

	@Test
	void domainPortsAreInterfacesNamedRepositoryOrPort() {
		classes()
			.that().resideInAPackage("..internal.domain..")
			.and().haveSimpleNameEndingWith("Repository")
			.should().beInterfaces()
			.check(classes);
		classes()
			.that().resideInAPackage("..internal.domain..")
			.and().areInterfaces()
			.should().haveSimpleNameEndingWith("Repository")
			.orShould().haveSimpleNameEndingWith("Port")
			.check(classes);
	}

	@Test
	void persistenceAdaptersImplementDomainPorts() {
		classes()
			.that().resideInAPackage("..persistence.adapter..")
			.should().implement(resideInAPackage("..internal.domain.."))
			.check(classes);
	}

	@Test
	void applicationInterfacesAreNamedAfterTheirRole() {
		classes()
			.that().resideInAPackage("..internal.application..")
			.and().areInterfaces()
			.and().areNotAnnotations()
			.should().haveSimpleNameEndingWith("UseCase")
			.orShould().haveSimpleNameEndingWith("Port")
			.orShould().haveSimpleNameEndingWith("Details")
			.orShould().haveSimpleNameEndingWith("Summary")
			.orShould().haveSimpleNameEndingWith("Mapper")
			.check(classes);
		classes()
			.that().haveSimpleNameEndingWith("UseCase")
			.should().beInterfaces()
			.check(classes);
	}

	@Test
	void noPortPackages() {
		classes()
			.should().resideOutsideOfPackage("..port..")
			.because("use cases live next to their services in application feature packages")
			.check(classes);
	}

	@Test
	void restPayloadsAreNamedRequestOrResponse() {
		classes()
			.that().resideInAPackage("..internal.interfaces.dtos..")
			.and().haveSimpleNameNotEndingWith("Builder")
			.should().haveSimpleNameEndingWith("Request")
			.orShould().haveSimpleNameEndingWith("Response")
			.check(classes);
	}

	@Test
	void interfaceAdaptersFollowNaming() {
		classes()
			.that().resideInAPackage("..internal.interfaces.mapper..")
			.and().haveSimpleNameNotEndingWith("MapperImpl")
			.should().haveSimpleNameEndingWith("Mapper")
			.check(classes);
		classes()
			.that().resideInAPackage("..internal.interfaces.websocket..")
			.should().haveSimpleNameEndingWith("Publisher")
			.check(classes);
		classes()
			.that().resideInAPackage("..internal.interfaces.rest..")
			.should().haveSimpleNameEndingWith("Controller")
			.check(classes);
	}

	@Test
	void mapStructMappersAreNamedMapper() {
		classes()
			.that().areAnnotatedWith(Mapper.class)
			.should().haveSimpleNameEndingWith("Mapper")
			.check(classes);
	}

	@Test
	void configurationClassesAreNamedConfig() {
		classes()
			.that().areAnnotatedWith(Configuration.class)
			.should().haveSimpleNameEndingWith("Config")
			.check(classes);
	}

	@Test
	void domainEventsFollowNaming() {
		classes()
			.that().areAssignableTo(DomainEvent.class)
			.and().doNotHaveModifier(ABSTRACT)
			.should().haveSimpleNameNotEndingWith("Event")
			.because("concrete events are named after the fact in past tense")
			.check(classes);
		classes()
			.that().areAssignableTo(DomainEvent.class)
			.and().haveModifier(ABSTRACT)
			.and().doNotHaveSimpleName("DomainEvent")
			.should().haveSimpleNameStartingWith("Abstract")
			.andShould().haveSimpleNameEndingWith("Event")
			.check(classes);
	}

	@Test
	void packagesAreFreeOfCycles() {
		slices()
			.matching(BASE_PACKAGE + ".(**)")
			.should().beFreeOfCycles()
			.check(classes);
	}

	@Test
	void webSocketIsSpelledWithCapitalS() {
		noClasses()
			.should().haveSimpleNameContaining("Websocket")
			.check(classes);
	}

	@Test
	void testClassesEndWithTests() {
		classes()
			.that(containTestMethods())
			.should().haveSimpleNameEndingWith("Tests")
			.check(testClasses);
	}

	@Test
	void moduleApiInterfacesAreNamedApi() {
		classes()
			.that().resideInAnyPackage(MODULE_ROOT_PACKAGES)
			.and().areInterfaces()
			.and().areNotAnnotations()
			.and().haveSimpleNameNotEndingWith("package-info")
			.should().haveSimpleNameEndingWith("Api")
			.because("the interfaces a module exposes to other modules are called <Something>Api")
			.allowEmptyShould(true)
			.check(classes);
	}

	@Test
	void apiTypesAreInterfacesInTheModuleRootPackage() {
		classes()
			.that().haveSimpleNameEndingWith("Api")
			.should().beInterfaces()
			.andShould().resideInAnyPackage(MODULE_ROOT_PACKAGES)
			.because("an Api is the public contract of a module and must not be hidden in internal packages")
			.check(classes);
	}

	@Test
	void apiImplementationsAreApplicationServices() {
		classes()
			.that().implement(simpleNameEndingWith("Api"))
			.should().resideInAPackage("..internal.application..")
			.andShould().haveSimpleNameEndingWith("Service")
			.check(classes);
	}
}