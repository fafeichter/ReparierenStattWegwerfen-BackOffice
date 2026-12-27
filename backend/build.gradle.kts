import org.openapitools.generator.gradle.plugin.tasks.GenerateTask
import org.springframework.boot.gradle.tasks.aot.ProcessAot
import org.springframework.boot.gradle.tasks.bundling.BootBuildImage
import org.springframework.boot.gradle.tasks.run.BootRun

plugins {
    java
    checkstyle
    jacoco
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
    alias(libs.plugins.hibernate.orm)
    alias(libs.plugins.graalvm.native)
    alias(libs.plugins.openapi.generator)
    alias(libs.plugins.plantuml)
}

val isMacOsOnAppleSilicon = System.getProperty("os.name").lowercase().contains("mac") &&
        System.getProperty("os.arch") in setOf("aarch64", "arm64")

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-liquibase")
    implementation("org.springframework.boot:spring-boot-starter-restclient")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.modulith:spring-modulith-starter-core")
    implementation("org.springframework.modulith:spring-modulith-starter-jdbc")
    implementation("org.springframework.modulith:spring-modulith-runtime")
    implementation(libs.springdoc.openapi.webmvc.ui)
    implementation("org.springframework.ai:spring-ai-starter-model-openai")
    implementation("org.springframework.ai:spring-ai-starter-model-google-genai")
    implementation("org.springframework.boot:spring-boot-starter-websocket")
    implementation(libs.mapstruct)
    compileOnly("org.projectlombok:lombok")
    compileOnly("org.hibernate.orm:hibernate-processor")
    annotationProcessor("org.hibernate.orm:hibernate-processor")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    developmentOnly("org.springframework.boot:spring-boot-docker-compose")
    if (isMacOsOnAppleSilicon) {
        developmentOnly("io.netty:netty-resolver-dns-native-macos::osx-aarch_64")
    }
    runtimeOnly("com.mysql:mysql-connector-j")
    developmentOnly("org.springframework.ai:spring-ai-spring-boot-docker-compose")
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
    annotationProcessor("org.projectlombok:lombok")
    annotationProcessor(libs.lombok.mapstruct.binding)
    annotationProcessor(libs.mapstruct.processor)
    testImplementation("org.springframework.boot:spring-boot-starter-actuator-test")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.boot:spring-boot-starter-liquibase-test")
    testImplementation("org.springframework.boot:spring-boot-starter-restclient-test")
    testImplementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server-test")
    testImplementation("org.springframework.boot:spring-boot-starter-security-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.springframework.ai:spring-ai-spring-boot-testcontainers")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-mysql")
    testImplementation("org.springframework.modulith:spring-modulith-starter-test")
    testCompileOnly("org.projectlombok:lombok")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testAnnotationProcessor("org.projectlombok:lombok")
}

val generators = sourceSets.create("generators") {
    compileClasspath += sourceSets.main.get().output + sourceSets.test.get().output
    runtimeClasspath += sourceSets.main.get().output + sourceSets.test.get().output
}

configurations[generators.implementationConfigurationName].extendsFrom(configurations.testImplementation.get())
configurations[generators.runtimeOnlyConfigurationName].extendsFrom(configurations.testRuntimeOnly.get())

dependencyManagement {
    imports {
        mavenBom("org.springframework.ai:spring-ai-bom:${libs.versions.spring.ai.get()}")
        mavenBom("org.springframework.modulith:spring-modulith-bom:${libs.versions.spring.modulith.get()}")
    }
}

hibernate {
    enhancement {
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
    reports {
        junitXml.required = true
    }
}

jacoco {
    toolVersion = libs.versions.jacoco.get()
}

tasks.test {
    finalizedBy(tasks.jacocoTestReport)
}

// Classes that count towards coverage, shared by the report and the threshold check.
val coverageClasses = sourceSets.main.get().output.classesDirs.asFileTree.matching {
    exclude(
        "**/BackofficeApplication*",
        "**/OpenApiSpecsGenerator*",
        "**/persistence/entity/**",
        "**/interfaces/dtos/**",
        "**/*MapperImpl*"
    )
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required = true
        html.required = true
    }
    val xml = reports.xml.outputLocation
    val html = reports.html.outputLocation
    doLast {
        // The last LINE counter in the XML report is the overall total.
        val (missed, covered) = Regex("""<counter type="LINE" missed="(\d+)" covered="(\d+)"/>""")
            .findAll(xml.get().asFile.readText()).last().destructured
        val pct = 100.0 * covered.toInt() / (missed.toInt() + covered.toInt())
        html.get().file("coverage-summary.json").asFile
            .writeText("""{"total":{"lines":{"pct":$pct}}}""")
    }
    classDirectories.setFrom(coverageClasses)
}

tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.test)
    classDirectories.setFrom(coverageClasses)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}

tasks.check {
    dependsOn(tasks.jacocoTestCoverageVerification)
}

// Copy the frontend assets into the backend resources.
val copyFrontendAssets = tasks.register<Copy>("copyFrontendAssets") {
    description = "Copies compiled frontend assets into the backend static resources"

    from(project(":frontend").projectDir.resolve("dist/browser"))
    into(layout.buildDirectory.dir("frontend-assets/static"))

    mustRunAfter(":frontend:npmBuild")
}

tasks.bootJar {
    from(copyFrontendAssets) {
        into("BOOT-INF/classes/static")
    }
}

tasks.named<BootBuildImage>("bootBuildImage") {
    imageName = "reparieren-statt-wegwerfen-backoffice"
    buildpacks = listOf(
        "urn:cnb:builder:paketo-buildpacks/java-native-image",
        "paketobuildpacks/health-checker:latest"
    )
    environment.put(
        "BP_NATIVE_IMAGE_BUILD_ARGUMENTS",
        $$"""--initialize-at-run-time=sun.security.util.Password$ConsoleHolder"""
    )
    environment.put("BP_HEALTH_CHECKER_ENABLED", "true")
    docker {
        imagePlatform = "linux/amd64"
    }
}

checkstyle {
    toolVersion = libs.versions.checkstyle.get()
    configFile = file("config/checkstyle/checkstyle.xml")
    maxWarnings = 0
}

tasks.withType<Checkstyle>().configureEach {
    classpath = files()
    exclude { it.file.path.contains("/build/generated/") }
}

tasks.named<BootRun>("bootRun") {
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

val apiModules = listOf("model", "businesspartner", "device", "accounting", "sparepart", "system")

val generateOpenApiSpecs = tasks.register<JavaExec>("generateOpenApiSpecs") {
    group = "openapi"
    description = "Generates OpenAPI JSON definitions"

    classpath = generators.runtimeClasspath
    mainClass = "at.reparierenstattwegwerfen.backoffice.OpenApiSpecsGenerator"

    outputs.files(
        apiModules.map { module ->
            layout.buildDirectory.file("openapi/$module.json")
        }
    )
    outputs.cacheIf { true }
}

val apiClientsTasks = apiModules.map { module ->
    val capitalizedModule = module.replaceFirstChar { it.uppercase() }

    tasks.register<GenerateTask>("generate${capitalizedModule}ApiClients") {
        group = "openapi"
        description = "Generates the $module TypeScript clients."

        generatorName = "typescript-angular"

        // Point to the location where our test writes the file
        inputSpec.set("${layout.buildDirectory.get()}/openapi/${module}.json")
        // Out of src/, into a sibling dir inside frontend so the TS
        // toolchain can still resolve it via a path alias
        outputDir.set("${project.rootDir}/frontend/build/generated/openapi/api/${module}")

        configOptions = mapOf(
            "supportsES6" to "true",
            "providedInRoot" to "true",
            "serviceSuffix" to "Service",
            "withHttpResource" to "true"
        )

        dependsOn(generateOpenApiSpecs)
    }
}

tasks.register("generateApiClients") {
    group = "openapi"
    description = "Generates all TypeScript API clients."

    dependsOn(apiClientsTasks)
}

plantuml {
    options {
        // where should the .svg be generated to (defaults to build/plantuml)
        outputDir = project.file("../docs/spring-modulith/")

        // output format (lowercase, defaults to svg)
        format = "svg"
    }

    diagrams {
        create("modules") {
            // .puml sourcefile, this can be also omitted and defaults to _<name>.puml_.
            sourceFile = project.file("${project.layout.buildDirectory.get()}/spring-modulith-docs/components.puml")
        }
    }
}

val generateSpringModulithPuml = tasks.register<JavaExec>("generateSpringModulithPuml") {
    group = "documentation"
    description = "Generates the Spring Modulith PlantUML files."

    classpath = generators.runtimeClasspath
    mainClass = "at.reparierenstattwegwerfen.backoffice.ModulithDocumentationGenerator"

    outputs.dir(layout.buildDirectory.dir("spring-modulith-docs"))
}

tasks.named("plantumlModules") {
    dependsOn(generateSpringModulithPuml)
}

tasks.register("generateModulithDoc") {
    group = "documentation"
    description = "Generates the module dependency SVG for the README"

    dependsOn("plantumlModules")
}

tasks.named<JavaCompile>("compileJava") {
    options.compilerArgs.addAll(
        listOf(
            "-Amapstruct.defaultComponentModel=spring",
            "-Amapstruct.unmappedTargetPolicy=ERROR",
            "-Amapstruct.unmappedSourcePolicy=IGNORE",
            "-Amapstruct.defaultInjectionStrategy=constructor"
        )
    )
}

tasks.withType<ProcessAot>().configureEach {
    args("--spring.profiles.active=prod")
}