package io.quarkiverse.datafaker.runtime;

import java.lang.reflect.InvocationTargetException;
import java.util.function.Function;

import io.quarkus.arc.BeanCreator;
import io.quarkus.arc.SyntheticCreationalContext;
import net.datafaker.providers.base.AbstractProvider;
import net.datafaker.providers.base.ProviderRegistration;

public class DatafakerProviderCreator implements BeanCreator<AbstractProvider<ProviderRegistration>> {
    @Override
    @SuppressWarnings("unchecked")
    public AbstractProvider<ProviderRegistration> create(
            SyntheticCreationalContext<AbstractProvider<ProviderRegistration>> context) {
        try {
            String providerClass = (String) context.getParams().get("provider");
            Class<?> provider = Thread.currentThread().getContextClassLoader().loadClass(providerClass);
            return DatafakerHolder.faker.getProvider((Class<AbstractProvider<ProviderRegistration>>) provider,
                    new Function<>() {
                        @Override
                        public AbstractProvider<ProviderRegistration> apply(ProviderRegistration providerRegistration) {
                            try {
                                return (AbstractProvider<ProviderRegistration>) provider
                                        .getDeclaredConstructor(ProviderRegistration.class).newInstance(providerRegistration);
                            } catch (InstantiationException | IllegalAccessException | InvocationTargetException
                                    | NoSuchMethodException e) {
                                throw new RuntimeException(e);
                            }
                        }
                    });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
