package hobist.backend.shared.infrastructure.cache;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Objects;

@Service
@Validated
@RequiredArgsConstructor
public class CacheInvalidationService {

    private final CacheManager cacheManager;

    public void evict(@NotBlank String cacheName, @NotEmpty Object... keys) {
        for (Object key : keys) {
            Objects.requireNonNull(key, "Cache key is required");
        }
        var cache = cacheManager.getCache(cacheName);
        if (cache == null) {
            throw new IllegalArgumentException("Unknown cache: " + cacheName);
        }
        for (Object key : keys) {
            cache.evict(key);
        }
    }
}
