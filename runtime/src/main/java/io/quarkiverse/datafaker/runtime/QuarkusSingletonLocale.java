package io.quarkiverse.datafaker.runtime;

import java.util.Locale;

import io.quarkus.runtime.ObjectSubstitution;
import net.datafaker.internal.helper.SingletonLocale;

public class QuarkusSingletonLocale {
    private final String locale;

    public QuarkusSingletonLocale(String locale) {
        this.locale = locale;
    }

    public String getLocale() {
        return locale;
    }

    public static final class Substitution implements ObjectSubstitution<SingletonLocale, QuarkusSingletonLocale> {
        @Override
        public QuarkusSingletonLocale serialize(SingletonLocale obj) {
            return new QuarkusSingletonLocale(obj.getLocale().toString());
        }

        @Override
        public SingletonLocale deserialize(QuarkusSingletonLocale obj) {
            return SingletonLocale.get(Locale.forLanguageTag(obj.getLocale()));
        }
    }
}
