package backend.system.design.productionGETAPI.cursor_scrollpagination.service;

import backend.system.design.productionGETAPI.cursor_scrollpagination.dto.EmployeeCursorResponse;
import backend.system.design.productionGETAPI.cursor_scrollpagination.dto.EmployeeScrollResponse;
import backend.system.design.productionGETAPI.cursor_scrollpagination.entity.EmployeeCursor;
import backend.system.design.productionGETAPI.cursor_scrollpagination.repository.EmployeeCursorRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.KeysetScrollPosition;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Window;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class EmployeeScrollService {

    private final EmployeeCursorRepository employeeRepository;

    public EmployeeScrollService(EmployeeCursorRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    private static final int WINDOW_SIZE = 5;

    @Transactional(readOnly = true)
    public EmployeeScrollResponse getEmployees(Long cursor) {

        // Step 1: Validate cursor

        if (cursor != null && cursor <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cursor must be a positive number"
            );
        }

        // Step 2: Create scroll position

        KeysetScrollPosition position;

        if (cursor == null) {

            // First request: Start from beginning

            position = ScrollPosition.keyset();

        } else {

            // Subsequent request: Resume from previous cursor

            position = ScrollPosition.forward(
                    Map.of("id", cursor)
            );
        }

        // Step 3: Fetch Window from repository

        Window<EmployeeCursor> employeeWindow =
                employeeRepository.findFirst5ByOrderByIdAsc(
                        position
                );

        // Step 4: Check whether next window exists

        boolean hasNext = employeeWindow.hasNext();

        // Step 5: Generate next cursor using Window position

        Long nextCursor = null;

        if (hasNext && !employeeWindow.isEmpty()) {

            KeysetScrollPosition nextPosition =
                    (KeysetScrollPosition) employeeWindow.positionAt(
                            employeeWindow.size() - 1
                    );

            Object idValue = nextPosition.getKeys().get("id");

            if (!(idValue instanceof Number number)) {

                throw new IllegalStateException(
                        "Unable to extract employee ID from scroll position"
                );
            }

            nextCursor = number.longValue();
        }

        // Step 6: Convert entities to DTOs

        List<EmployeeCursorResponse> employees =
                employeeWindow.getContent()
                        .stream()
                        .map(EmployeeCursorResponse::from)
                        .toList();

        // Step 7: Return response

        return new EmployeeScrollResponse(
                employees,
                nextCursor,
                hasNext,
                WINDOW_SIZE,
                employees.size()
        );
    }

}
