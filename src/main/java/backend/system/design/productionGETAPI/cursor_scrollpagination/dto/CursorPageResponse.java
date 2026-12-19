package backend.system.design.productionGETAPI.cursor_scrollpagination.dto;


import java.util.List;

public record CursorPageResponse<T>(

        List<T> content,

        Long nextCursor,

        boolean hasNext,

        int limit,

        int returnedCount

) {
}
