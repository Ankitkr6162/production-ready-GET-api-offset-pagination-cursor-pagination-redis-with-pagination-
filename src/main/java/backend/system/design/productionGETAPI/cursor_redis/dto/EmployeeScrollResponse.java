package backend.system.design.productionGETAPI.cursor_redis.dto;


import java.util.List;

public record EmployeeScrollResponse(

        List<EmployeeRedisResponse> content,

        String nextCursor,

        boolean hasNext,

        int windowSize,

        int returnedCount

) {
}
