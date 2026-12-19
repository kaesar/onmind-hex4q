package co.onmind.hex.infrastructure.cache;

import co.onmind.hex.application.ports.out.CachePort;
import io.quarkus.redis.datasource.RedisDataSource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.jboss.logging.Logger;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

@ApplicationScoped
@CircuitBreaker(
    requestVolumeThreshold = 5,
    failureRatio = 0.5,
    delay = 10,
    delayUnit = ChronoUnit.SECONDS,
    successThreshold = 1
)
public class RedisCacheAdapter implements CachePort {

    private static final Logger logger = Logger.getLogger(RedisCacheAdapter.class);

    private final RedisDataSource redis;

    @Inject
    public RedisCacheAdapter(RedisDataSource redis) {
        this.redis = redis;
    }

    @Override
    public String get(String key) {
        String value = redis.value(String.class).get(key);
        logger.debugf("Redis GET key=%s hit=%s", key, value != null);
        return value;
    }

    @Override
    public void set(String key, String value, Duration ttl) {
        long seconds = Math.max(1, ttl.toSeconds());
        redis.value(String.class).setex(key, seconds, value);
        logger.debugf("Redis SET key=%s ttl=%ds", key, seconds);
    }

    @Override
    public void evict(String key) {
        int deleted = redis.key(String.class).del(key);
        logger.debugf("Redis EVICT key=%s deleted=%d", key, deleted);
    }
}
