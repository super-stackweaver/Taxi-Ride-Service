plugins {
    kotlin("jvm") version "1.9.24"
}

group = "com.cloudpay"
version = "1.0.0"

kotlin {
    jvmToolchain(21)
}

dependencies {
    testImplementation(kotlin("test"))
}

val runDomainTests by tasks.registering(JavaExec::class) {
    group = "verification"
    description = "Runs the domain-level TDD tests without requiring an HTTP/API layer."
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.cloudpay.taxi.TestRunnerKt")
}

tasks.named("check") {
    dependsOn(runDomainTests)
}
