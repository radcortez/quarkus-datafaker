package io.quarkiverse.datafaker.runtime;

import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;

import net.datafaker.Faker;

@Singleton
public class DatafakerProducer {
    @Produces
    Faker faker() {
        return DatafakerHolder.faker;
    }
}
