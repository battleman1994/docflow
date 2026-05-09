plugins {
}

dependencies {
    implementation(project(":docflow-common"))
    implementation(project(":docflow-document"))
    implementation(project(":docflow-storage"))

    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-security")
    runtimeOnly("org.postgresql:postgresql")
}
