package io.quarkiverse.datafaker.runtime;

import net.datafaker.Faker;

public class DatafakerHolder {
    static volatile Faker faker;
}
