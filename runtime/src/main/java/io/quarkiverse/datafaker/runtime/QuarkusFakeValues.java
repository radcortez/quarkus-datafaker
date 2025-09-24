package io.quarkiverse.datafaker.runtime;

import java.util.Map;

import io.quarkus.runtime.ObjectSubstitution;
import net.datafaker.service.FakeValues;
import net.datafaker.service.FakeValuesContext;
import net.datafaker.service.FakeValuesInterface;

public class QuarkusFakeValues implements FakeValuesInterface {
    private final FakeValuesContext fakeValuesContext;

    public QuarkusFakeValues(FakeValuesContext fakeValuesContext) {
        this.fakeValuesContext = fakeValuesContext;
    }

    @Override
    public Map<String, Object> get(String key) {
        return null;
    }

    public FakeValuesContext getFakeValuesContext() {
        return fakeValuesContext;
    }

    public static class Substitution implements ObjectSubstitution<FakeValues, QuarkusFakeValues> {
        @Override
        public QuarkusFakeValues serialize(FakeValues obj) {
            return new QuarkusFakeValues(obj.getFakeValuesContext());
        }

        @Override
        public FakeValues deserialize(QuarkusFakeValues obj) {
            return FakeValues.of(obj.getFakeValuesContext());
        }
    }
}
