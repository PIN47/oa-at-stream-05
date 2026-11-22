plugins {
    id("java")
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.9.1"))
    testImplementation("org.junit.jupiter:junit-jupiter")

    implementation("io.rest-assured:rest-assured:6.0.0")
    implementation("org.assertj:assertj-core:3.27.7")
    implementation("com.fasterxml.jackson.core:jackson-core:2.22.3")
    implementation("tools.jackson.core:jackson-databind:3.2.3")

}

tasks.test {
    useJUnitPlatform()
}

tasks.register<Test>("RunSmokeApiTest_TestFour"){
    group = "MyTasks"
    println("Task is started!")
    useJUnitPlatform {
        include("**/smoke/*Test.class")
        //includeTags("Smoke")
    }
}
