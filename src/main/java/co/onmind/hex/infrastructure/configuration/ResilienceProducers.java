package co.onmind.hex.infrastructure.configuration;

import io.smallrye.faulttolerance.api.Guard;
import io.smallrye.faulttolerance.api.RateLimit;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;
import io.smallrye.common.annotation.Identifier;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.temporal.ChronoUnit;

@ApplicationScoped
public class ResilienceProducers {

    @ConfigProperty(name = "app.resilience.abc.max-concurrent-calls", defaultValue = "20")
    int abcMaxConcurrent;

    @ConfigProperty(name = "app.resilience.abc.rate-limit-per-period", defaultValue = "50")
    int abcRateLimit;

    @ConfigProperty(name = "app.resilience.blob.max-concurrent-calls", defaultValue = "10")
    int blobMaxConcurrent;

    @ConfigProperty(name = "app.resilience.blob.rate-limit-per-period", defaultValue = "20")
    int blobRateLimit;

    @Produces
    @Singleton
    @Identifier("abc")
    public Guard abcGuard() {
        return Guard.create()
                .withDescription("abc-guard")
                .withBulkhead().limit(abcMaxConcurrent).done()
                .withCircuitBreaker().done()
                .withRateLimit().limit(abcRateLimit).window(1, ChronoUnit.SECONDS).done()
                .build();
    }

    @Produces
    @Singleton
    @Identifier("blob")
    public Guard blobGuard() {
        return Guard.create()
                .withDescription("blob-guard")
                .withBulkhead().limit(blobMaxConcurrent).done()
                .withCircuitBreaker().done()
                .withRateLimit().limit(blobRateLimit).window(1, ChronoUnit.SECONDS).done()
                .build();
    }
}
