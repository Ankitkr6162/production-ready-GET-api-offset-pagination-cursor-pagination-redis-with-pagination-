package backend.system.design.productionGETAPI.offsetpagination_basic.controller;

import backend.system.design.productionGETAPI.offsetpagination_basic.entity.Employee;
import backend.system.design.productionGETAPI.offsetpagination_basic.service.EmployeeService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pagination-basic/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public Page<Employee> getEmployees(

            @RequestParam(required = false)
            String search,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "name")
            String sortBy,

            @RequestParam(defaultValue = "asc")
            String sortDir

    ) {

        return employeeService.searchEmployees(
                search,
                page,
                size,
                sortBy,
                sortDir
        );
    }
}
