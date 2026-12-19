package backend.system.design.productionGETAPI.cursor_redis.controller;


import backend.system.design.productionGETAPI.cursor_redis.dto.EmployeeScrollResponse;
import backend.system.design.productionGETAPI.cursor_redis.service.EmployeeRedisScrollService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cursor-redis")
public class EmployeeRedisController {


    private final EmployeeRedisScrollService employeeRedisScrollService;

    public EmployeeRedisController(EmployeeRedisScrollService employeeScrollService) {

        this.employeeRedisScrollService = employeeScrollService;
    }

    @GetMapping("/scroll")
    public EmployeeScrollResponse scrollEmployees(
            @RequestParam(required = false) String cursor,
            @RequestParam(required = false) String department

    ) {
        return employeeRedisScrollService.getEmployees(cursor, department);
    }
}
