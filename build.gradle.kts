plugins {
    java
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.github.onacit"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenLocal() // epost-openapi-proxy SNAPSHOTs
    mavenCentral()
}

dependencies {
    implementation("io.github.jinahya:epost-openapi-proxy:0.9.3-SNAPSHOT")
    runtimeOnly("com.github.ben-manes.caffeine:caffeine")
    // reactor-netty brings in only osx-x86_64 (https://github.com/netty/netty/issues/12582)
    runtimeOnly("io.netty:netty-resolver-dns-native-macos::osx-aarch_64")
}

tasks.bootRun {
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}
