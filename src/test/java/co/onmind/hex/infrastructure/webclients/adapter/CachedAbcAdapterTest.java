package co.onmind.hex.infrastructure.webclients.adapter;

import co.onmind.hex.application.dto.AbcResponse;
import co.onmind.hex.application.ports.out.CachePort;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@QuarkusTest
class CachedAbcAdapterTest {

    @InjectMock
    AbcAdapter abcAdapter;

    @InjectMock
    CachePort cachePort;

    @Inject
    CachedAbcAdapter cachedAbcAdapter;

    @Inject
    JsonMapper jsonMapper;

    @Test
    @DisplayName("CachedAbcAdapter returns cached response on HIT")
    void cachedHit() throws Exception {
        AbcResponse cached = new AbcResponse(true, 200, "OK", 5, List.of());
        when(cachePort.get(anyString())).thenReturn(jsonMapper.writeValueAsString(cached));

        AbcResponse result = cachedAbcAdapter.sheet("s", "f", "c");

        assertEquals(5, result.total());
        verifyNoInteractions(abcAdapter);
    }

    @Test
    @DisplayName("CachedAbcAdapter fetches and caches on MISS")
    void cachedMiss() {
        when(cachePort.get(anyString())).thenReturn(null);
        AbcResponse fresh = new AbcResponse(true, 200, "OK", 2, List.of());
        when(abcAdapter.sheet("s", "f", "c")).thenReturn(fresh);

        AbcResponse result = cachedAbcAdapter.sheet("s", "f", "c");

        assertEquals(2, result.total());
        verify(cachePort).set(anyString(), anyString(), any(Duration.class));
    }

    @Test
    @DisplayName("CachedAbcAdapter falls back to delegate on cache error")
    void cachedError() {
        when(cachePort.get(anyString())).thenThrow(new RuntimeException("redis down"));
        AbcResponse fresh = new AbcResponse(true, 200, "OK", 3, List.of());
        when(abcAdapter.sheet("s", "f", "c")).thenReturn(fresh);

        AbcResponse result = cachedAbcAdapter.sheet("s", "f", "c");

        assertEquals(3, result.total());
    }
}
