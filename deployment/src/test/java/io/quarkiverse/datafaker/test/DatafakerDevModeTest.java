package io.quarkiverse.datafaker.test;

import static org.hamcrest.core.Is.is;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkus.runtime.StartupEvent;
import io.quarkus.test.QuarkusDevModeTest;
import io.restassured.RestAssured;
import io.vertx.ext.web.Router;
import net.datafaker.providers.base.AbstractProvider;
import net.datafaker.providers.base.ProviderRegistration;

public class DatafakerDevModeTest {
    @RegisterExtension
    static final QuarkusDevModeTest TEST = new QuarkusDevModeTest()
            .setArchiveProducer(() -> ShrinkWrap.create(JavaArchive.class)
                    .addClass(App.class)
                    .addClass(MangaHeroes.class)
                    .addAsResource("manga_heroes.yml", "en/manga_heroes.yml"));

    @Test
    public void reload() {
        RestAssured.when().get("/faker").then().statusCode(200);

        TEST.deleteResourceFile("en/manga_heroes.yml");

        RestAssured.when().get("/faker").then().statusCode(500);

        TEST.addResourceFile("en/manga_heroes.yml", """
                en:
                  faker:
                    manga_heroes:
                      name:
                        - "Goku"
                """);

        RestAssured.when().get("/faker").then().statusCode(200).body(is("Goku"));
    }

    public static class MangaHeroes extends AbstractProvider<ProviderRegistration> {
        public MangaHeroes(ProviderRegistration faker) {
            super(faker);
        }

        public String name() {
            return resolve("manga_heroes.name");
        }
    }

    @ApplicationScoped
    public static class App {
        @Inject
        Router router;
        @Inject
        MangaHeroes mangaHeroes;

        public void register(@Observes StartupEvent ev) {
            router.get("/faker").handler(rc -> rc.response().end(mangaHeroes.name()));
        }
    }
}
