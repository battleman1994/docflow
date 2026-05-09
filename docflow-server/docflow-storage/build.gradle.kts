plugins {
    id("io.spring.dependency-management")
}

dependencies {
    implementation(project(":docflow-common"))

    implementation("io.minio:minio:8.5.14")
    implementation("org.springframework.boot:spring-boot-starter-web")
}
