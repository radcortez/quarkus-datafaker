package io.quarkiverse.datafaker.runtime;

import java.net.URL;
import java.util.Locale;

import io.quarkus.runtime.ObjectSubstitution;
import net.datafaker.service.FakeValuesContext;

public class QuarkusFakeValuesContext {
    private final String locale;
    private final String filename;
    private final String path;
    private final URL url;

    public QuarkusFakeValuesContext(String locale, String filename, String path, URL url) {
        this.locale = locale;
        this.filename = filename;
        this.path = path;
        this.url = url;
    }

    public String getLocale() {
        return locale;
    }

    public String getFilename() {
        return filename;
    }

    public String getPath() {
        return path;
    }

    public URL getUrl() {
        return url;
    }

    public static class Substitution implements ObjectSubstitution<FakeValuesContext, QuarkusFakeValuesContext> {
        @Override
        public QuarkusFakeValuesContext serialize(FakeValuesContext obj) {
            return new QuarkusFakeValuesContext(obj.getLocale().toString(), obj.getFilename(), obj.getPath(), obj.getUrl());
        }

        @Override
        public FakeValuesContext deserialize(QuarkusFakeValuesContext obj) {
            return FakeValuesContext.of(Locale.forLanguageTag(obj.getLocale()), obj.getFilename(), obj.getPath(), obj.getUrl());
        }
    }
}
