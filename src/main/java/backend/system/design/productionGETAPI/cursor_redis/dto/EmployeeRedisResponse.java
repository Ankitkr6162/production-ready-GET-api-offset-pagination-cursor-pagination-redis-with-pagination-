package backend.system.design.productionGETAPI.cursor_redis.dto;

import backend.system.design.productionGETAPI.cursor_redis.entity.EmployeeRedis;


public record EmployeeRedisResponse(

        Long id, String name, String department, String email

) {

    public static EmployeeRedisResponse from(EmployeeRedis employee) {

        return new EmployeeRedisResponse(employee.getId(), employee.getName(), employee.getDepartment(), employee.getEmail());
    }
}
