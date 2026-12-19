package backend.system.design.productionGETAPI.offsetpagination_advance.dto;

import backend.system.design.productionGETAPI.offsetpagination_advance.entity.EmployeeAdvance;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EmployeeResponse(

        Long id,

        String name,

        String email,

        String department,

        BigDecimal salary,

        Boolean active,

        LocalDateTime createdAt

) {

    public static EmployeeResponse from(EmployeeAdvance employee) {

        return new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getSalary(),
                employee.getActive(),
                employee.getCreatedAt()
        );
    }
}
