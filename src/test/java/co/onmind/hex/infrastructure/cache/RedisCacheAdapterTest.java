package co.onmind.hex.infrastructure.cache;

import co.onmind.hex.application.ports.out.CachePort;
import io.quarkus.redis.datasource.RedisDataSource;
import io.quarkus.redis.datasource.keys.KeyCommands;
import io.quarkus.redis.datasource.value.ValueCommands;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@QuarkusTest
class RedisCacheAdapterTest {

    @InjectMock
    RedisDataSource redisDataSource;

    @Inject
    RedisCacheAdapter adapter;

    ValueCommands<String, String> valueCommands;
    KeyCommands<String> keyCommands;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        valueCommands = mock(ValueCommands.class);
        keyCommands = mock(KeyCommands.class);
        when(redisDataSource.value(String.class)).thenReturn(valueCommands);
        when(redisDataSource.key(String.class)).thenReturn(keyCommands);
    }

    @Test
    @DisplayName("get delegates to Redis value commands")
    void get() {
        when(valueCommands.get("k")).thenReturn("v");
        assertEquals("v", adapter.get("k"));
    }

    @Test
    @DisplayName("set delegates with TTL")
    void set() {
        adapter.set("k", "v", Duration.ofSeconds(60));
        verify(valueCommands).setex(eq("k"), anyLong(), eq("v"));
    }

    @Test
    @DisplayName("evict deletes key")
    void evict() {
        adapter.evict("k");
        verify(keyCommands).del("k");
    }
}
