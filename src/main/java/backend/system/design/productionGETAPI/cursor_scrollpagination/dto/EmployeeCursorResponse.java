package backend.system.design.productionGETAPI.cursor_scrollpagination.dto;


import backend.system.design.productionGETAPI.cursor_scrollpagination.entity.EmployeeCursor;

public record EmployeeCursorResponse(

        Long id,
        String name,
        String email,
        String department

) {

    public static EmployeeCursorResponse from(EmployeeCursor employee) {

        return new EmployeeCursorResponse(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getDepartment()
        );
    }
}
