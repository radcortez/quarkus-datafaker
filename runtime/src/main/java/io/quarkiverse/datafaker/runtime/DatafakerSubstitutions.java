package io.quarkiverse.datafaker.runtime;

import java.util.Random;
import java.util.random.RandomGenerator;

import com.oracle.svm.core.annotate.Alias;
import com.oracle.svm.core.annotate.RecomputeFieldValue;
import com.oracle.svm.core.annotate.RecomputeFieldValue.Kind;
import com.oracle.svm.core.annotate.Substitute;
import com.oracle.svm.core.annotate.TargetClass;

import net.datafaker.service.RandomService;

public class DatafakerSubstitutions {
    @TargetClass(RandomService.class)
    static final class Target_RandomService {
        @Alias
        @RecomputeFieldValue(kind = Kind.FromAlias)
        public static Random SHARED_RANDOM = new Random();
        @Alias
        @RecomputeFieldValue(kind = Kind.Reset)
        private RandomGenerator random;

        @Substitute
        public int hashCode() {
            return 0;
        }
    }
}
