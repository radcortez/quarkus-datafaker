package io.quarkiverse.datafaker.deployment;

import java.net.URL;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.jboss.jandex.ClassInfo;
import org.jboss.jandex.ClassType;
import org.jboss.jandex.Type;
import org.jboss.jandex.Type.Kind;

import io.quarkiverse.datafaker.runtime.DatafakerProducer;
import io.quarkiverse.datafaker.runtime.DatafakerProviderCreator;
import io.quarkiverse.datafaker.runtime.DatafakerRecorder;
import io.quarkiverse.datafaker.runtime.QuarkusFakeValues;
import io.quarkiverse.datafaker.runtime.QuarkusFakeValuesContext;
import io.quarkiverse.datafaker.runtime.QuarkusFakerContext;
import io.quarkiverse.datafaker.runtime.QuarkusSingletonLocale;
import io.quarkus.arc.deployment.AdditionalBeanBuildItem;
import io.quarkus.arc.deployment.BeanRegistrationPhaseBuildItem;
import io.quarkus.arc.deployment.BeanRegistrationPhaseBuildItem.BeanConfiguratorBuildItem;
import io.quarkus.arc.processor.BeanConfigurator;
import io.quarkus.arc.processor.DotNames;
import io.quarkus.deployment.annotations.BuildProducer;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.annotations.ExecutionTime;
import io.quarkus.deployment.annotations.Record;
import io.quarkus.deployment.builditem.CombinedIndexBuildItem;
import io.quarkus.deployment.builditem.FeatureBuildItem;
import io.quarkus.deployment.builditem.HotDeploymentWatchedFileBuildItem;
import io.quarkus.deployment.builditem.ServiceStartBuildItem;
import io.quarkus.deployment.builditem.nativeimage.ReflectiveClassBuildItem;
import io.quarkus.deployment.recording.RecorderContext;
import io.quarkus.runtime.LocalesBuildTimeConfig;
import io.smallrye.config.common.utils.StringUtil;
import net.datafaker.Faker;
import net.datafaker.internal.helper.SingletonLocale;
import net.datafaker.providers.base.AbstractProvider;
import net.datafaker.service.FakeValues;
import net.datafaker.service.FakeValuesContext;
import net.datafaker.service.FakeValuesGrouping;
import net.datafaker.service.FakeValuesService;
import net.datafaker.service.FakerContext;
import net.datafaker.service.RandomService;

class DatafakerProcessor {
    private static final String FEATURE = "datafaker";

    @BuildStep
    FeatureBuildItem feature() {
        return new FeatureBuildItem(FEATURE);
    }

    @BuildStep
    void providers(
            LocalesBuildTimeConfig localesBuildTimeConfig,
            CombinedIndexBuildItem combinedIndex,
            BuildProducer<HotDeploymentWatchedFileBuildItem> hotDeploymentWatchedFile,
            BuildProducer<DatafakerProviderBuildItem> datafakerProviders) {

        Locale locale = localesBuildTimeConfig.defaultLocale().orElse(Locale.ENGLISH);
        for (ClassInfo fakerProvider : combinedIndex.getIndex().getAllKnownSubclasses(AbstractProvider.class)) {
            String fileName = locale.getLanguage() + "/" + StringUtil.skewer(fakerProvider.simpleName(), '_') + ".yml";
            URL resource = Thread.currentThread().getContextClassLoader().getResource(fileName);
            // TODO - Maybe throw an error if resource not found?
            if (resource != null) {
                hotDeploymentWatchedFile.produce(new HotDeploymentWatchedFileBuildItem(fileName));
                datafakerProviders.produce(new DatafakerProviderBuildItem(fakerProvider, resource));
            }
        }
    }

    @BuildStep
    void create(
            LocalesBuildTimeConfig localesBuildTimeConfig,
            List<DatafakerProviderBuildItem> providers,
            BuildProducer<DatafakerBuildItem> datafaker) {

        Locale locale = localesBuildTimeConfig.defaultLocale().orElse(Locale.ENGLISH);
        FakerContext context = new QuarkusFakerContext(locale, new RandomService());

        FakeValuesService fakeValuesService = new FakeValuesService();
        fakeValuesService.updateFakeValuesInterfaceMap(context.getLocaleChain());
        for (DatafakerProviderBuildItem provider : providers) {
            fakeValuesService.addUrl(locale, provider.getFakerResource());
        }

        Faker faker = new Faker(fakeValuesService, context);
        datafaker.produce(new DatafakerBuildItem(faker));
    }

    @BuildStep
    void beans(BuildProducer<AdditionalBeanBuildItem> additionalBeans) {
        additionalBeans.produce(new AdditionalBeanBuildItem(DatafakerProducer.class));
    }

    @BuildStep
    void providerBeans(
            BeanRegistrationPhaseBuildItem beanRegistration,
            List<DatafakerProviderBuildItem> providers,
            BuildProducer<BeanConfiguratorBuildItem> beanConfigurator) {

        for (DatafakerProviderBuildItem provider : providers) {
            BeanConfigurator<Object> bean = beanRegistration.getContext()
                    .configure(provider.getFakerProvider().name())
                    .defaultBean()
                    .types(Type.create(provider.getFakerProvider().name(), Kind.CLASS))
                    .creator(DatafakerProviderCreator.class)
                    .param("provider", provider.getFakerProvider().name().toString())
                    .addInjectionPoint(ClassType.create(DotNames.INJECTION_POINT));
            beanConfigurator.produce(new BeanConfiguratorBuildItem(bean));
        }
    }

    @BuildStep
    @Record(ExecutionTime.STATIC_INIT)
    ServiceStartBuildItem init(
            DatafakerRecorder recorder,
            RecorderContext recorderContext,
            DatafakerBuildItem datafaker) throws Exception {

        recorderContext.registerNonDefaultConstructor(Faker.class.getConstructor(FakeValuesService.class, FakerContext.class),
                faker -> List.of(faker.fakeValuesService(), faker.getContext()));

        recorderContext.registerNonDefaultConstructor(QuarkusFakerContext.class.getConstructor(RandomService.class),
                fakerContext -> List.of(fakerContext.getRandomService()));

        recorderContext.registerNonDefaultConstructor(FakeValuesService.class.getConstructor(Map.class),
                fakeValuesService -> List.of(Map.copyOf(fakeValuesService.getFakeValuesInterfaceMap())));

        recorderContext.registerNonDefaultConstructor(FakeValuesGrouping.class.getConstructor(Map.class),
                fakeValuesGrouping -> List.of(fakeValuesGrouping.getFakeValues()));

        recorderContext.registerSubstitution(SingletonLocale.class, QuarkusSingletonLocale.class,
                QuarkusSingletonLocale.Substitution.class);
        recorderContext.registerSubstitution(FakeValues.class, QuarkusFakeValues.class, QuarkusFakeValues.Substitution.class);
        recorderContext.registerSubstitution(FakeValuesContext.class, QuarkusFakeValuesContext.class,
                QuarkusFakeValuesContext.Substitution.class);

        recorder.faker(datafaker.getFaker());
        datafaker.getFaker().getContext().setLocale(null);

        return new ServiceStartBuildItem("faker");
    }

    @BuildStep
    void nativeImage(
            List<DatafakerProviderBuildItem> providers,
            BuildProducer<ReflectiveClassBuildItem> reflectiveClass) {

        for (DatafakerProviderBuildItem provider : providers) {
            reflectiveClass
                    .produce(ReflectiveClassBuildItem.builder(provider.getFakerProvider().toString()).constructors().build());
        }
    }
}
