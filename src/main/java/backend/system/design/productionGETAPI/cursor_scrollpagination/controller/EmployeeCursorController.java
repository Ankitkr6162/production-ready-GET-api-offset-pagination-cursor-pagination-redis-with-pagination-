package backend.system.design.productionGETAPI.cursor_scrollpagination.controller;


import backend.system.design.productionGETAPI.cursor_scrollpagination.dto.CursorPageResponse;
import backend.system.design.productionGETAPI.cursor_scrollpagination.dto.EmployeeCursorResponse;
import backend.system.design.productionGETAPI.cursor_scrollpagination.dto.EmployeeScrollResponse;
import backend.system.design.productionGETAPI.cursor_scrollpagination.service.EmployeeCursorService;
import backend.system.design.productionGETAPI.cursor_scrollpagination.service.EmployeeScrollService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cursor-pagination/employees")
public class EmployeeCursorController {

    private final EmployeeCursorService employeeService;

    private final EmployeeScrollService employeeScrollService;

    public EmployeeCursorController(EmployeeCursorService employeeService, EmployeeScrollService employeeScrollService) {
        this.employeeService = employeeService;
        this.employeeScrollService = employeeScrollService;
    }

    // Manual cursor based api
    @GetMapping("/cursor")
    public CursorPageResponse<EmployeeCursorResponse> getEmployees(

            @RequestParam(required = false) Long cursor,

            @RequestParam(defaultValue = "20") int size

    ) {
        return employeeService.getEmployees(cursor, size);
    }

    // jpa scroll api
    @GetMapping("/scroll")
    public EmployeeScrollResponse getEmployees(

            @RequestParam(required = false) Long cursor

    ) {
        return employeeScrollService.getEmployees(cursor);
    }
}
