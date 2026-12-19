package backend.system.design.productionGETAPI.offsetpagination_advance.controller;

import backend.system.design.productionGETAPI.offsetpagination_advance.dto.EmployeeResponse;
import backend.system.design.productionGETAPI.offsetpagination_advance.dto.EmployeeSearchCriteria;
import backend.system.design.productionGETAPI.offsetpagination_advance.dto.PageResponse;
import backend.system.design.productionGETAPI.offsetpagination_advance.service.EmployeeAdvanceService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pagination-advance/employees")
public class EmployeeAdvanceController {

    private final EmployeeAdvanceService employeeService;

    public EmployeeAdvanceController(EmployeeAdvanceService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public PageResponse<EmployeeResponse> searchEmployees(

            @ModelAttribute EmployeeSearchCriteria criteria,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "20") int size,

            @RequestParam(defaultValue = "createdAt") String sortBy,

            @RequestParam(defaultValue = "desc") String sortDir

    ) {

        return employeeService.searchEmployees(criteria, page, size, sortBy, sortDir);
    }
}
