package io.quarkiverse.datafaker.deployment;

import java.net.URL;

import org.jboss.jandex.ClassInfo;

import io.quarkus.builder.item.MultiBuildItem;

public final class DatafakerProviderBuildItem extends MultiBuildItem {
    private final ClassInfo fakerProvider;
    private final URL fakerResource;

    public DatafakerProviderBuildItem(ClassInfo fakerProvider, URL fakerResource) {
        this.fakerProvider = fakerProvider;
        this.fakerResource = fakerResource;
    }

    public ClassInfo getFakerProvider() {
        return fakerProvider;
    }

    public URL getFakerResource() {
        return fakerResource;
    }
}
