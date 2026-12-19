package backend.system.design.productionGETAPI.cursor_redis.service;


import backend.system.design.productionGETAPI.cursor_redis.cache.EmployeeScrollCache;
import backend.system.design.productionGETAPI.cursor_redis.cache.EmployeeScrollCacheKeyFactory;
import backend.system.design.productionGETAPI.cursor_redis.cursor.CursorCodec;
import backend.system.design.productionGETAPI.cursor_redis.dto.EmployeeScrollResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.OptionalLong;

@Service
public class EmployeeRedisScrollService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeRedisScrollService.class);

    private final EmployeeScrollCache employeeScrollCache;

    private final EmployeeScrollCacheKeyFactory cacheKeyFactory;

    private final EmployeeScrollQueryService queryService;

    private final CursorCodec cursorCodec;

    public EmployeeRedisScrollService(EmployeeScrollCache employeeScrollCache, EmployeeScrollCacheKeyFactory cacheKeyFactory, EmployeeScrollQueryService queryService, CursorCodec cursorCodec) {

        this.employeeScrollCache = employeeScrollCache;
        this.cacheKeyFactory = cacheKeyFactory;
        this.queryService = queryService;
        this.cursorCodec = cursorCodec;
    }

    public EmployeeScrollResponse getEmployees(String cursor, String department) {

        // Step 1: Normalize department

        department = normalizeDepartment(department);

        // Step 2: Decode cursor

        Long lastSeenId = null;

        if (cursor != null && !cursor.isBlank()) {

            lastSeenId = cursorCodec.decode(cursor, department);
        }

        // Step 3: Get Redis cache generation

        OptionalLong generation = employeeScrollCache.currentGeneration();

        String cacheKey = null;

        // Step 4: Generate cache key and check Redis

        if (generation.isPresent()) {

            cacheKey = cacheKeyFactory.create(generation.getAsLong(), lastSeenId, department);

            Optional<EmployeeScrollResponse> cachedResponse = employeeScrollCache.get(cacheKey);

            if (cachedResponse.isPresent()) {

                log.info("Returning employee window from Redis");

                return cachedResponse.get();
            }
        }

        // Step 5: Cache miss or Redis unavailable
        // Retrieve from database using JPA Scroll API

        log.info("Employee scroll cache MISS. Loading from MySQL");

        EmployeeScrollResponse response = queryService.loadWindow(lastSeenId, department);

        // Step 6: Store response in Redis

        if (cacheKey != null) {

            employeeScrollCache.put(cacheKey, response);
        }

        // Step 7: Return response

        return response;
    }

    private String normalizeDepartment(String department) {

        if (department == null || department.isBlank()) {
            return null;
        }

        String normalized = department.trim();

        if (normalized.length() > 100) {

            throw new IllegalArgumentException("Department cannot exceed 100 characters");
        }

        return normalized;
    }
}
