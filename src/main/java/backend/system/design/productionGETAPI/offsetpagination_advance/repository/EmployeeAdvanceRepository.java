package backend.system.design.productionGETAPI.offsetpagination_advance.repository;


import backend.system.design.productionGETAPI.offsetpagination_advance.entity.EmployeeAdvance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EmployeeAdvanceRepository
        extends JpaRepository<EmployeeAdvance, Long>,
        JpaSpecificationExecutor<EmployeeAdvance> {

}
