import com.github.gradle.node.npm.task.NpmTask

plugins {
    base
    alias(libs.plugins.node.gradle)
}

val skipFrontendBuild = providers.gradleProperty("skipFrontendBuild").map(String::toBoolean).orElse(false)

node {
    npmInstallCommand = if (System.getenv("CI").toBoolean()) "ci" else "install"
}

tasks.clean {
    delete("dist")
}

val npmTest = tasks.register<NpmTask>("npmTest") {
    description = "Runs Angular frontend unit tests"
    group = "verification"

    args.set(listOf("run", "test"))

    dependsOn(tasks.npmInstall, project(":backend").tasks.named("generateApiClients"))
}

val npmESLint = tasks.register<NpmTask>("npmESLint") {
    description = "Lints the Angular frontend with ESLint"
    group = "verification"

    args.set(listOf("run", "lint"))

    dependsOn(tasks.npmInstall)
}

val npmPrettier = tasks.register<NpmTask>("npmPrettier") {
    description = "Checks the Angular frontend formatting with Prettier"
    group = "verification"

    args.set(listOf("run", "prettier"))

    dependsOn(tasks.npmInstall)
}

tasks.check {
    dependsOn(npmESLint, npmPrettier, npmTest)
}

val npmBuild = tasks.register<NpmTask>("npmBuild") {
    description = "Builds the frontend production assets"
    group = "build"

    args.set(listOf("run", "prod"))
    dependsOn(tasks.npmInstall, project(":backend").tasks.named("generateApiClients"))
    enabled = !skipFrontendBuild.get()
}

tasks.assemble {
    dependsOn(npmBuild)
}