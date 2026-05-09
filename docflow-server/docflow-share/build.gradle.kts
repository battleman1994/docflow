plugins {
    id("io.spring.dependency-management")
}

dependencies {
    implementation(project(":docflow-common"))
    implementation(project(":docflow-document"))

    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    runtimeOnly("org.postgresql:postgresql")
}
