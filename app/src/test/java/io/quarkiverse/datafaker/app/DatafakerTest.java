package io.quarkiverse.datafaker.app;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class DatafakerTest {
    @Inject
    MangaHeroes mangaHeroes;

    @Test
    void faker() {
        Assertions.assertNotNull(mangaHeroes.name());
    }
}
