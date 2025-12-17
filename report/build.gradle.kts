plugins {
    kotlin("jvm")
    `java-library`
    `maven-publish`
}

group = rootProject.group
version = rootProject.version

repositories { mavenCentral() }

dependencies {
    api("com.fasterxml.jackson.module:jackson-module-kotlin:2.17.+")

    // DOCX генерация
    implementation("org.apache.poi:poi-ooxml:5.2.5")

    // (опционально) для работы с датами/форматированием
    implementation(kotlin("stdlib"))

    testImplementation("org.junit.jupiter:junit-jupiter:5.10.3")
}

tasks.withType<Test> {
    useJUnitPlatform()
}
