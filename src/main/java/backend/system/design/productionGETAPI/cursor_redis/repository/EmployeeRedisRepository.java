package backend.system.design.productionGETAPI.cursor_redis.repository;

import backend.system.design.productionGETAPI.cursor_redis.entity.EmployeeRedis;
import org.springframework.data.domain.KeysetScrollPosition;
import org.springframework.data.domain.Window;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRedisRepository extends JpaRepository<EmployeeRedis, Long> {

    // Fetch all employees in windows of 100
    Window<EmployeeRedis> findFirst100ByOrderByIdAsc(KeysetScrollPosition position);

    // Fetch employees department-wise in windows of 100
    Window<EmployeeRedis> findFirst100ByDepartmentIgnoreCaseOrderByIdAsc(String department, KeysetScrollPosition position);
}
