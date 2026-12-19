package backend.system.design.productionGETAPI.cursor_redis.cache;


import backend.system.design.productionGETAPI.cursor_redis.dto.EmployeeScrollResponse;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.dao.DataAccessException;

import org.springframework.data.redis.core.StringRedisTemplate;

import org.springframework.stereotype.Component;


import java.time.Duration;

import java.util.Optional;
import java.util.OptionalLong;

@Component
public class EmployeeScrollCache {

    private static final Logger log =
            LoggerFactory.getLogger(EmployeeScrollCache.class);

    private static final String GENERATION_KEY =
            "employees-cursor:cache-generation";

    private final StringRedisTemplate redisTemplate;

    private final JsonMapper jsonMapper;

    private final Duration cacheTtl;

    public EmployeeScrollCache(
            StringRedisTemplate redisTemplate,
            JsonMapper jsonMapper,
            @Value("${app.employee-scroll.cache-ttl:PT2M}")
            Duration cacheTtl
    ) {

        this.redisTemplate = redisTemplate;
        this.jsonMapper = jsonMapper;
        this.cacheTtl = cacheTtl;
    }

    // Get current cache generation

    public OptionalLong currentGeneration() {

        try {

            redisTemplate.opsForValue()
                    .setIfAbsent(GENERATION_KEY, "0");

            String value = redisTemplate.opsForValue()
                    .get(GENERATION_KEY);

            return OptionalLong.of(
                    value == null ? 0 : Long.parseLong(value)
            );

        } catch (DataAccessException |
                 NumberFormatException exception) {

            log.warn("Redis generation lookup failed", exception);

            return OptionalLong.empty();
        }
    }

    // Retrieve cached employee window

    public Optional<EmployeeScrollResponse> get(String cacheKey) {

        String cachedJson;

        try {

            cachedJson = redisTemplate.opsForValue()
                    .get(cacheKey);

        } catch (DataAccessException exception) {

            log.warn("Redis read failed. Falling back to MySQL.", exception);

            return Optional.empty();
        }

        if (cachedJson == null) {
            return Optional.empty();
        }

        try {

            EmployeeScrollResponse response =
                    jsonMapper.readValue(
                            cachedJson,
                            EmployeeScrollResponse.class
                    );

            log.info("Employee scroll cache HIT");

            return Optional.of(response);

        } catch (JacksonException exception) {

            log.warn("Invalid cached JSON. Treating as cache miss.", exception);

            deleteQuietly(cacheKey);

            return Optional.empty();
        }
    }

    // Store employee response in Redis

    public void put(
            String cacheKey,
            EmployeeScrollResponse response
    ) {

        try {

            String json = jsonMapper.writeValueAsString(response);

            redisTemplate.opsForValue().set(
                    cacheKey,
                    json,
                    cacheTtl
            );

            log.info("Employee scroll response cached");

        } catch (JacksonException exception) {

            log.error("Unable to serialize employee response", exception);

        } catch (DataAccessException exception) {

            log.warn("Redis write failed", exception);
        }
    }

    // Invalidate all logical cache entries

    public void invalidateAll() {

        try {

            redisTemplate.opsForValue()
                    .increment(GENERATION_KEY);

            log.info("Employee scroll cache invalidated");

        } catch (DataAccessException exception) {

            log.error("Unable to invalidate Redis cache", exception);
        }
    }

    private void deleteQuietly(String key) {

        try {

            redisTemplate.delete(key);

        } catch (DataAccessException exception) {

            log.warn("Unable to delete invalid Redis entry", exception);
        }
    }
}
