plugins {
}

dependencies {
    implementation(project(":docflow-common"))
    implementation(project(":docflow-storage"))
    implementation(project(":docflow-document"))

    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-amqp")
    implementation("org.springframework.boot:spring-boot-starter-websocket")
}
