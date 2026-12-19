package backend.system.design.productionGETAPI.cursor_redis.cache;


import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

import java.security.MessageDigest;

import java.util.Base64;

@Component
public class EmployeeScrollCacheKeyFactory {

    public String create(
            long generation,
            Long cursor,
            String department
    ) {

        String normalizedDepartment = department == null
                ? ""
                : department.trim().toLowerCase();

        String keyData =
                "version=1"
                        + "|generation=" + generation
                        + "|department=" + normalizedDepartment
                        + "|cursor=" + (cursor == null ? "START" : cursor)
                        + "|size=100"
                        + "|sort=id:asc";

        return "employees-cursor:scroll:v1:g"
                + generation
                + ":"
                + hash(keyData);
    }

    private String hash(String value) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(hash);

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Unable to generate Redis cache key",
                    exception
            );
        }
    }
}
