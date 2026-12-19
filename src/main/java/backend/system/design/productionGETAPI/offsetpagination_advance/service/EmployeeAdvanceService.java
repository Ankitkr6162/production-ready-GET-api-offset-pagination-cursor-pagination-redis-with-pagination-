package backend.system.design.productionGETAPI.offsetpagination_advance.service;

import backend.system.design.productionGETAPI.offsetpagination_advance.dto.EmployeeResponse;
import backend.system.design.productionGETAPI.offsetpagination_advance.dto.EmployeeSearchCriteria;
import backend.system.design.productionGETAPI.offsetpagination_advance.dto.PageResponse;
import backend.system.design.productionGETAPI.offsetpagination_advance.entity.EmployeeAdvance;
import backend.system.design.productionGETAPI.offsetpagination_advance.exception.BadRequestException;
import backend.system.design.productionGETAPI.offsetpagination_advance.repository.EmployeeAdvanceRepository;
import backend.system.design.productionGETAPI.offsetpagination_advance.specification.EmployeeSpecification;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class EmployeeAdvanceService {

    private final EmployeeAdvanceRepository employeeRepository;

    private static final int MAX_PAGE_SIZE = 100;

    private static final Map<String, String> SORT_FIELDS = Map.of("name", "name", "salary", "salary", "department", "department", "createdAt", "createdAt");

    public EmployeeAdvanceService(EmployeeAdvanceRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public PageResponse<EmployeeResponse> searchEmployees(

            EmployeeSearchCriteria criteria,

            int page,

            int size,

            String sortBy,

            String sortDir

    ) {

        // Step 1: Validate pagination

        validatePagination(page, size);

        // Step 2: Validate filters

        validateCriteria(criteria);

        // Step 3: Create sorting configuration

        Sort sort = createSort(sortBy, sortDir);

        // Step 4: Create pageable object

        Pageable pageable = PageRequest.of(page, size, sort);

        // Step 5: Create dynamic specification

        var specification = EmployeeSpecification.filter(criteria);

        // Step 6: Execute query

        Page<EmployeeAdvance> employeePage = employeeRepository.findAll(specification, pageable);

        // Step 7: Convert Entity to DTO

        Page<EmployeeResponse> responsePage = employeePage.map(EmployeeResponse::from);

        // Step 8: Return custom pagination response

        return PageResponse.from(responsePage);
    }

    private void validatePagination(int page, int size) {

        if (page < 0) {

            throw new BadRequestException("Page number cannot be negative");
        }

        if (size <= 0 || size > MAX_PAGE_SIZE) {

            throw new BadRequestException("Page size must be between 1 and " + MAX_PAGE_SIZE);
        }
    }

    private void validateCriteria(EmployeeSearchCriteria criteria) {

        if (criteria.getQ() != null && criteria.getQ().trim().length() > 100) {

            throw new BadRequestException("Search text cannot exceed 100 characters");
        }

        if (criteria.getDepartment() != null && criteria.getDepartment().trim().length() > 100) {

            throw new BadRequestException("Department cannot exceed 100 characters");
        }

        BigDecimal minSalary = criteria.getMinSalary();

        BigDecimal maxSalary = criteria.getMaxSalary();

        if (minSalary != null && minSalary.signum() < 0) {

            throw new BadRequestException("Minimum salary cannot be negative");
        }

        if (maxSalary != null && maxSalary.signum() < 0) {

            throw new BadRequestException("Maximum salary cannot be negative");
        }

        if (minSalary != null && maxSalary != null && minSalary.compareTo(maxSalary) > 0) {

            throw new BadRequestException("Minimum salary cannot exceed maximum salary");
        }

        if (criteria.getCreatedFrom() != null && criteria.getCreatedTo() != null && criteria.getCreatedFrom().isAfter(criteria.getCreatedTo())) {

            throw new BadRequestException("Created from date cannot be after created to date");
        }
    }

    private Sort createSort(String sortBy, String sortDir) {

        String requestedField = (sortBy == null || sortBy.isBlank()) ? "createdAt" : sortBy;

        // Whitelist permitted sorting fields

        String entityField = SORT_FIELDS.get(requestedField);

        if (entityField == null) {

            throw new BadRequestException("Invalid sorting field: " + requestedField);
        }

        Sort.Direction direction;

        if ("asc".equalsIgnoreCase(sortDir)) {

            direction = Sort.Direction.ASC;

        } else if ("desc".equalsIgnoreCase(sortDir)) {

            direction = Sort.Direction.DESC;

        } else {

            throw new BadRequestException("Sort direction must be either asc or desc");
        }

        // Add ID as a tie-breaker for deterministic ordering

        return Sort.by(direction, entityField).and(Sort.by(Sort.Direction.ASC, "id"));
    }
}
