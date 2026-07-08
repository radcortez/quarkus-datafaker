package io.quarkiverse.datafaker.test;

import jakarta.inject.Inject;

import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkus.test.QuarkusExtensionTest;
import net.datafaker.Faker;
import net.datafaker.providers.base.AbstractProvider;
import net.datafaker.providers.base.ProviderRegistration;

public class DatafakerTest {
    @RegisterExtension
    static final QuarkusExtensionTest TEST = new QuarkusExtensionTest()
            .setArchiveProducer(() -> ShrinkWrap.create(JavaArchive.class)
                    .addAsResource("manga_heroes.yml", "en/manga_heroes.yml"));

    @Inject
    Faker faker;
    @Inject
    MangaHeroes mangaHeroes;

    @Test
    void faker() {
        Assertions.assertNotNull(faker.name().firstName());
        Assertions.assertNotNull(mangaHeroes.name());
    }

    public static class MangaHeroes extends AbstractProvider<ProviderRegistration> {
        public MangaHeroes(ProviderRegistration faker) {
            super(faker);
        }

        public String name() {
            return resolve("manga_heroes.name");
        }
    }
}
