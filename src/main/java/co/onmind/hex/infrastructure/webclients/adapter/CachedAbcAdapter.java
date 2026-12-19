package co.onmind.hex.infrastructure.webclients.adapter;

import co.onmind.hex.application.dto.AbcRequest;
import co.onmind.hex.application.dto.AbcResponse;
import co.onmind.hex.application.ports.out.AbcPort;
import co.onmind.hex.application.ports.out.CachePort;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;

@ApplicationScoped
@Alternative
@Priority(1)
public class CachedAbcAdapter implements AbcPort {

    private static final Logger logger = Logger.getLogger(CachedAbcAdapter.class);

    private final AbcAdapter delegate;
    private final CachePort cache;
    private final JsonMapper jsonMapper;

    @ConfigProperty(name = "app.xdb.cache.enabled", defaultValue = "true")
    boolean enabled;

    @ConfigProperty(name = "app.xdb.cache.ttl-seconds", defaultValue = "300")
    long ttlSeconds;

    @Inject
    public CachedAbcAdapter(AbcAdapter delegate, CachePort cache, JsonMapper jsonMapper) {
        this.delegate = delegate;
        this.cache = cache;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public AbcResponse sheet(String show, String from, String some) {
        if (!enabled) {
            return delegate.sheet(show, from, some);
        }

        String key = cacheKey(show, from, some);

        try {
            String cached = cache.get(key);
            if (cached != null && !cached.isBlank()) {
                logger.debugf("Cache HIT key=%s", key);
                return jsonMapper.readValue(cached, AbcResponse.class);
            }
        } catch (Exception e) {
            logger.debugf("Cache read error for key=%s, falling back to delegate: %s", key, e.getMessage());
        }

        AbcResponse response = delegate.sheet(show, from, some);
        
        try {
            String json = jsonMapper.writeValueAsString(response);
            cache.set(key, json, Duration.ofSeconds(Math.max(1, ttlSeconds)));
        } catch (Exception e) {
            logger.debugf("Cache write error for key=%s: %s", key, e.getMessage());
        }
        
        return response;
    }

    @Override
    public AbcResponse exec(AbcRequest request) {
        return delegate.exec(request);
    }

    private String cacheKey(String show, String from, String some) {
        return "abc:sheet:%s:%s:%s".formatted(
                show != null ? show : "",
                from != null ? from : "",
                some != null ? some : ""
        );
    }
}
