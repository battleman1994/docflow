plugins {
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}

dependencies {
    implementation(project(":docflow-common"))
    implementation(project(":docflow-auth"))
    implementation(project(":docflow-document"))
    implementation(project(":docflow-conversion"))
    implementation(project(":docflow-share"))
    implementation(project(":docflow-storage"))

    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("io.micrometer:micrometer-registry-prometheus")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.3")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    testRuntimeOnly("com.h2database:h2")
}
