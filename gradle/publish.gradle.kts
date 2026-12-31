// Two targets: the Forgejo registry, with PACKAGE_TOKEN set by CI, and a folder that the GitHub workflow of the mirror
// zips and uploads to Maven Central. Central wants everything signed; SIGNING_KEY and SIGNING_PASSWORD do that.
apply(plugin = "signing")

val repository = "https://github.com/JensvandeWiel/rui-compose"

configure<PublishingExtension> {
    repositories {
        maven {
            name = "forgejo"
            url = uri("https://git.rotaros.internal/api/packages/Rotaros/maven")
            credentials(HttpHeaderCredentials::class) {
                name = "Authorization"
                value = "token ${providers.environmentVariable("PACKAGE_TOKEN").orNull.orEmpty().trim()}"
            }
            authentication { create<HttpHeaderAuthentication>("header") }
        }
        maven {
            name = "central"
            url = uri(rootProject.layout.buildDirectory.dir("central"))
        }
    }
    publications.withType<MavenPublication>().configureEach {
        // Central asks for a javadoc jar and accepts an empty one. Its own jar for each publication, as each signs it.
        val publication = name
        artifact(
            tasks.register<Jar>("${publication}JavadocJar") {
                archiveClassifier.set("javadoc")
                archiveBaseName.set("${project.name}-$publication")
                from(rootProject.file("NOTICE"))
            },
        )
        pom {
            name.set(artifactId)
            description.set("rui for Compose Multiplatform: ${project.name}")
            url.set(repository)
            licenses {
                license {
                    name.set("rui Compose License")
                    url.set("$repository/blob/main/LICENSE")
                }
            }
            developers {
                developer {
                    id.set("JensvandeWiel")
                    name.set("Jens van de Wiel")
                    url.set("https://github.com/JensvandeWiel")
                }
            }
            scm {
                url.set(repository)
                connection.set("scm:git:$repository.git")
                developerConnection.set("scm:git:$repository.git")
            }
        }
    }
}

tasks.withType<Jar>().configureEach {
    from(rootProject.files("LICENSE", "NOTICE")) { into("META-INF/rui") }
}

val signingKey = providers.environmentVariable("SIGNING_KEY").orNull
if (!signingKey.isNullOrBlank()) {
    configure<SigningExtension> {
        useInMemoryPgpKeys(signingKey, providers.environmentVariable("SIGNING_PASSWORD").orNull.orEmpty())
        sign(extensions.getByType<PublishingExtension>().publications)
    }
}
