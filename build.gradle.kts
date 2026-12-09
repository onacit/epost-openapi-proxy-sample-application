import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    java
    // https://plugins.gradle.org/plugin/org.springframework.boot
    id("org.springframework.boot") version "4.2.0"
}

group = "com.github.onacit"
version = "0.0.1-SNAPSHOT"
description = "proxy application for openapi.epost.go.kr"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenLocal()
    mavenCentral()
    maven {
        url = uri("https://central.sonatype.com/repository/maven-snapshots/")
        mavenContent { snapshotsOnly() }
    }
}

dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))
    // https://central.sonatype.com/artifact/io.github.jinahya/epost-openapi-proxy/versions
    implementation("io.github.jinahya:epost-openapi-proxy:0.9.3-SNAPSHOT")
    // the cache provider for both the gateway's local response cache and the /api caches
    runtimeOnly("com.github.ben-manes.caffeine:caffeine")

    // https://github.com/netty/netty/issues/12582
    // reactor-netty-core brings in only the osx-x86_64 classifier; add the one for this machine
    if (System.getProperty("os.name").lowercase().contains("mac")) {
        val classifier = when (System.getProperty("os.arch")) {
            "aarch64" -> "osx-aarch_64"
            "x86_64", "amd64" -> "osx-x86_64"
            else -> null
        }
        if (classifier != null) {
            runtimeOnly("io.netty:netty-resolver-dns-native-macos") {
                artifact { this.classifier = classifier }
            }
        }
    }
}

tasks.jar {
    // only the executable jar is built, as with spring-boot-maven-plugin's repackage
    enabled = false
}

tasks.bootJar {
    manifest {
        // https://dzone.com/articles/automatic-module-name-calling-all-java-library-maintainers
        attributes("Automatic-Module-Name" to "com.github.onacit.epost.openapi.proxy.sample.application")
    }
}

tasks.bootRun {
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}
