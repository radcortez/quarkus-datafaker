package io.quarkiverse.datafaker.deployment;

import io.quarkus.builder.item.SimpleBuildItem;
import net.datafaker.Faker;

public final class DatafakerBuildItem extends SimpleBuildItem {
    private final Faker faker;

    public DatafakerBuildItem(final Faker faker) {
        this.faker = faker;
    }

    public Faker getFaker() {
        return faker;
    }
}
