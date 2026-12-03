plugins {
    id("buildlogic.kotlin-application-conventions")
    id("com.avast.gradle.docker-compose") version "0.17.0"
    id("com.google.protobuf") version "0.9.5"
}

dependencies {
    implementation(project(":core"))
    implementation(project(":utilities"))

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")

    implementation("mysql:mysql-connector-java:8.0.25")

    implementation("io.netty:netty-all:4.1.74.Final")

    implementation("io.insert-koin:koin-core:3.2.1")

    implementation("commons-beanutils:commons-beanutils:1.9.4")

    implementation("com.google.protobuf:protobuf-java:4.33.1")
    implementation("com.google.protobuf:protobuf-java-util:4.33.1")

    testImplementation(dependencies.project(mapOf("path" to ":core", "configuration" to "testOutput")))
    testImplementation("io.insert-koin:koin-test:3.2.1")
}

application {
    mainClass = "fr.rob.game.Main"
}

tasks.named<JavaExec>("run") {
    // Coroutine names in thread names + stack traces across suspensions (dev only)
    jvmArgs("-Dkotlinx.coroutines.debug")
}

dockerCompose {
    dockerComposeWorkingDirectory.set(project.rootProject.projectDir)
    setProjectName("coder")
    removeVolumes.set(false)
    useDockerComposeV2.set(true)
    useComposeFiles.set(listOf("compose.yaml"))
    isRequiredBy(tasks.run)
}

dockerCompose.nested("test").apply {
    dockerComposeWorkingDirectory.set(project.rootProject.projectDir)
    setProjectName("coder-test")
    useDockerComposeV2.set(true)
    useComposeFiles.set(listOf("compose.test.yaml"))
    isRequiredBy(tasks.test)
}

sourceSets {
    main {
        proto {
            srcDir("${rootProject.projectDir}/proto")
        }
    }
}

protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:3.25.3"
    }
}
