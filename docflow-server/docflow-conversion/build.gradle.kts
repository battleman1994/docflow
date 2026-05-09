plugins {
    id("io.spring.dependency-management")
}

dependencies {
    implementation(project(":docflow-common"))
    implementation(project(":docflow-storage"))

    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-amqp")
    implementation("org.springframework.boot:spring-boot-starter-websocket")
}
