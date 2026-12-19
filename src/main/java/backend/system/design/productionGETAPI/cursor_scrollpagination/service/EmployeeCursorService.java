package backend.system.design.productionGETAPI.cursor_scrollpagination.service;


import backend.system.design.productionGETAPI.cursor_scrollpagination.dto.CursorPageResponse;
import backend.system.design.productionGETAPI.cursor_scrollpagination.dto.EmployeeCursorResponse;
import backend.system.design.productionGETAPI.cursor_scrollpagination.entity.EmployeeCursor;
import backend.system.design.productionGETAPI.cursor_scrollpagination.repository.EmployeeCursorRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EmployeeCursorService {

    private final EmployeeCursorRepository employeeRepository;

    private static final int MAX_PAGE_SIZE = 100;

    public EmployeeCursorService(EmployeeCursorRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Transactional(readOnly = true)
    public CursorPageResponse<EmployeeCursorResponse> getEmployees(Long cursor, int size) {

        // Step 1: Validate cursor

        if (cursor != null && cursor < 0) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cursor cannot be negative");
        }

        // Step 2: Validate page size

        if (size < 1 || size > MAX_PAGE_SIZE) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page size must be between 1 and 100");
        }

        // Step 3: Set initial cursor

        // If cursor is not provided, start from the beginning.
        // Employee IDs are positive in this example.

        Long lastSeenId = cursor == null ? 0L : cursor;

        // Step 4: Fetch size + 1 records

        // Extra record tells us whether another batch exists.

        List<EmployeeCursor> employees = employeeRepository.findByIdGreaterThanOrderByIdAsc(lastSeenId, PageRequest.of(0, size + 1));

        // Step 5: Check whether another batch exists

        boolean hasNext = employees.size() > size;

        // Step 6: Remove the extra record

        List<EmployeeCursor> result;

        if (hasNext) {

            result = employees.subList(0, size);

        } else {

            result = employees;
        }

        // Step 7: Generate next cursor

        Long nextCursor = null;

        if (hasNext && !result.isEmpty()) {

            EmployeeCursor lastEmployee = result.get(result.size() - 1);

            nextCursor = lastEmployee.getId();
        }

        // Step 8: Convert Entity to DTO

        List<EmployeeCursorResponse> response = result.stream().map(EmployeeCursorResponse::from).toList();

        // Step 9: Return custom response

        return new CursorPageResponse<>(response, nextCursor, hasNext, size, response.size());
    }
}
