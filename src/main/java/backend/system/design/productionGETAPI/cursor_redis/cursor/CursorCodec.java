package backend.system.design.productionGETAPI.cursor_redis.cursor;



import backend.system.design.productionGETAPI.cursor_redis.exception.InvalidCursorException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import java.nio.charset.StandardCharsets;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import java.util.Base64;

@Component
public class CursorCodec {

    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private final byte[] secret;

    public CursorCodec(
            @Value("${app.cursor.secret}") String secret
    ) {

        this.secret = secret.getBytes(StandardCharsets.UTF_8);

        if (this.secret.length < 32) {
            throw new IllegalArgumentException(
                    "Cursor signing secret must contain at least 32 bytes"
            );
        }
    }

    // Generate a signed cursor

    public String encode(Long employeeId, String department) {

        if (employeeId == null || employeeId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid employee ID"
            );
        }

        String filterHash = fingerprint(department);

        // Payload contains ID and filter fingerprint

        String payload = employeeId + ":" + filterHash;

        String encodedPayload = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                        payload.getBytes(StandardCharsets.UTF_8)
                );

        String signature = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(sign(encodedPayload));

        return encodedPayload + "." + signature;
    }

    // Validate and decode the cursor

    public Long decode(String token, String department) {

        try {

            if (token == null || token.isBlank() || token.length() > 512) {
                throw new InvalidCursorException(
                        "Invalid cursor"
                );
            }

            String[] parts = token.split("\\.", -1);

            if (parts.length != 2) {
                throw new InvalidCursorException(
                        "Invalid cursor format"
                );
            }

            String encodedPayload = parts[0];

            byte[] suppliedSignature =
                    Base64.getUrlDecoder().decode(parts[1]);

            byte[] expectedSignature = sign(encodedPayload);

            // Constant-time signature comparison

            if (!MessageDigest.isEqual(
                    expectedSignature,
                    suppliedSignature
            )) {

                throw new InvalidCursorException(
                        "Invalid cursor signature"
                );
            }

            String payload = new String(
                    Base64.getUrlDecoder().decode(encodedPayload),
                    StandardCharsets.UTF_8
            );

            String[] values = payload.split(":", -1);

            if (values.length != 2) {
                throw new InvalidCursorException(
                        "Invalid cursor payload"
                );
            }

            Long employeeId = Long.parseLong(values[0]);

            if (employeeId <= 0) {
                throw new InvalidCursorException(
                        "Invalid cursor position"
                );
            }

            // Ensure the cursor belongs to the same filter

            String expectedFilterHash = fingerprint(department);

            if (!MessageDigest.isEqual(
                    expectedFilterHash.getBytes(StandardCharsets.UTF_8),
                    values[1].getBytes(StandardCharsets.UTF_8)
            )) {

                throw new InvalidCursorException(
                        "Cursor does not match the supplied filters"
                );
            }

            return employeeId;

        } catch (InvalidCursorException exception) {

            throw exception;

        } catch (Exception exception) {

            throw new InvalidCursorException(
                    "Invalid or malformed cursor"
            );
        }
    }

    // Sign the encoded payload

    private byte[] sign(String value) {

        try {

            Mac mac = Mac.getInstance(HMAC_ALGORITHM);

            SecretKeySpec key = new SecretKeySpec(
                    secret,
                    HMAC_ALGORITHM
            );

            mac.init(key);

            return mac.doFinal(
                    value.getBytes(StandardCharsets.UTF_8)
            );

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Unable to sign cursor",
                    exception
            );
        }
    }

    // Generate a SHA-256 filter fingerprint

    private String fingerprint(String department) {

        try {

            String value = department == null
                    ? ""
                    : department.trim().toLowerCase();

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(hash);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 is not available",
                    exception
            );
        }
    }
}
