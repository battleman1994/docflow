plugins {
    id("io.spring.dependency-management")
}

dependencies {
    implementation(project(":docflow-common"))
    implementation(project(":docflow-storage"))
    implementation(project(":docflow-conversion"))

    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.flywaydb:flyway-core")
    implementation("org.flywaydb:flyway-database-postgresql")
    runtimeOnly("org.postgresql:postgresql")
}
