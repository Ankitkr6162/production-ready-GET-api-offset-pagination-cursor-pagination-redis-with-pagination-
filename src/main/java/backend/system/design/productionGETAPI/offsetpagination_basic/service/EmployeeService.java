package backend.system.design.productionGETAPI.offsetpagination_basic.service;

import backend.system.design.productionGETAPI.offsetpagination_basic.entity.Employee;
import backend.system.design.productionGETAPI.offsetpagination_basic.repository.EmployeeRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public Page<Employee> searchEmployees(
            String search,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {

        // Basic pagination validation
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page must be greater than or equal to 0"
            );
        }

        if (size <= 0 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        // Create sorting configuration
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        // Create Pageable object
        Pageable pageable = PageRequest.of(
                page,
                size,
                sort
        );

        // Search or fetch all employees
        if (search != null && !search.trim().isEmpty()) {

            String searchText = search.trim();

            return employeeRepository
                    .findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                            searchText,
                            searchText,
                            pageable
                    );
        }

        return employeeRepository.findAll(pageable);
    }
}
