package io.quarkiverse.datafaker.runtime;

import java.util.Locale;

import org.eclipse.microprofile.config.ConfigProvider;

import io.quarkus.runtime.LocalesBuildTimeConfig;
import io.smallrye.config.SmallRyeConfig;
import net.datafaker.service.FakerContext;
import net.datafaker.service.RandomService;

public class QuarkusFakerContext extends FakerContext {
    private Locale locale;

    public QuarkusFakerContext(final RandomService randomService) {
        super(geLocaleFromConfig(), randomService);
        this.locale = geLocaleFromConfig();
    }

    public QuarkusFakerContext(Locale locale, RandomService randomService) {
        super(locale, randomService);
        this.locale = locale;
    }

    @Override
    public void setLocale(Locale locale) {
        super.setLocale(locale);
        this.locale = locale;
    }

    @Override
    public Locale getLocale() {
        return locale;
    }

    private static Locale geLocaleFromConfig() {
        return ConfigProvider.getConfig().unwrap(SmallRyeConfig.class).getConfigMapping(LocalesBuildTimeConfig.class)
                .defaultLocale().orElse(Locale.ENGLISH);
    }
}
