package backend.system.design.productionGETAPI.cursor_scrollpagination.dto;


import backend.system.design.productionGETAPI.cursor_scrollpagination.entity.EmployeeCursor;

import java.util.List;

public record EmployeeScrollResponse(

        List<EmployeeCursorResponse> content,

        Long nextCursor,

        boolean hasNext,

        int windowSize,

        int returnedCount

) {
}
