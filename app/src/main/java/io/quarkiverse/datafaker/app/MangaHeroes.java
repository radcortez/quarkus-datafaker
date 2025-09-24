package io.quarkiverse.datafaker.app;

import net.datafaker.providers.base.AbstractProvider;
import net.datafaker.providers.base.ProviderRegistration;

public class MangaHeroes extends AbstractProvider<ProviderRegistration> {
    public MangaHeroes(ProviderRegistration faker) {
        super(faker);
    }

    public String name() {
        return resolve("manga_heroes.name");
    }
}
