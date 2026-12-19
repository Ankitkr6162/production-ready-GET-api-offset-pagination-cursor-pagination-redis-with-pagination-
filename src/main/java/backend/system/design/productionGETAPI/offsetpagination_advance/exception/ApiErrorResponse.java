package backend.system.design.productionGETAPI.offsetpagination_advance.exception;

import java.time.Instant;

public record ApiErrorResponse(

        Instant timestamp,

        int status,

        String error,

        String message,

        String path

) {
}
