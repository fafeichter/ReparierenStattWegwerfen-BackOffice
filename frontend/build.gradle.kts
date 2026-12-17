import com.github.gradle.node.npm.task.NpmTask

plugins {
    java
    alias(libs.plugins.node.gradle)
}

val skipFrontendBuild = project.findProperty("skipFrontendBuild")?.toString()?.toBoolean() ?: false

tasks.clean {
    delete("dist")
}

// Custom task to handle 'npm run test'
val npmTest = tasks.register<NpmTask>("npmTest") {
    description = "Runs Angular frontend unit tests"
    group = "verification"

    args.set(listOf("run", "test"))

    dependsOn(tasks.npmInstall, project(":backend").tasks.named("generateApiClients"))
}

val npmLint = tasks.register<NpmTask>("npmLint") {
    description = "Lints the Angular frontend with ESLint"
    group = "verification"

    args.set(listOf("run", "lint"))

    dependsOn(tasks.npmInstall)
}

val npmFormatCheck = tasks.register<NpmTask>("npmFormatCheck") {
    description = "Checks the frontend formatting with Prettier"
    group = "verification"

    args.set(listOf("run", "format:check"))

    dependsOn(tasks.npmInstall)
}

val npmFormat = tasks.register<NpmTask>("npmFormat") {
    description = "Formats the frontend with Prettier"
    group = "formatting"

    args.set(listOf("run", "format"))

    dependsOn(tasks.npmInstall)
}

tasks.check {
    dependsOn(npmLint, npmFormatCheck)
}

// Bind the Angular test task to Gradle's native lifecycle
tasks.test {
    dependsOn(npmTest)
}

// Custom task to handle 'npm run prod'
val npmBuild = tasks.register<NpmTask>("npmBuild") {
    description = "Builds the frontend production assets"
    args.set(listOf("run", "prod"))
    dependsOn(tasks.npmInstall, project(":backend").tasks.named("generateApiClients"))
    onlyIf { !skipFrontendBuild }
}

// Tells Gradle to run the frontend build whenever a JAR is requested
tasks.jar {
    dependsOn(npmBuild)
    // Skips creating a jar if there are no compiled classes/resources
    onlyIf { !sourceSets["main"].output.isEmpty }
}