package io.quarkiverse.datafaker.runtime;

import io.quarkus.runtime.annotations.Recorder;
import net.datafaker.Faker;

@Recorder
public class DatafakerRecorder {
    public void faker(final Faker faker) {
        DatafakerHolder.faker = faker;
    }
}
