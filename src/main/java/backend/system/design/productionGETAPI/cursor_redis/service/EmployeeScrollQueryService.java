package backend.system.design.productionGETAPI.cursor_redis.service;



import backend.system.design.productionGETAPI.cursor_redis.cursor.CursorCodec;
import backend.system.design.productionGETAPI.cursor_redis.dto.EmployeeRedisResponse;
import backend.system.design.productionGETAPI.cursor_redis.dto.EmployeeScrollResponse;
import backend.system.design.productionGETAPI.cursor_redis.entity.EmployeeRedis;
import backend.system.design.productionGETAPI.cursor_redis.repository.EmployeeRedisRepository;
import org.springframework.data.domain.KeysetScrollPosition;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Window;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class EmployeeScrollQueryService {

    public static final int WINDOW_SIZE = 100;

    private final EmployeeRedisRepository employeeRepository;

    private final CursorCodec cursorCodec;

    public EmployeeScrollQueryService(
            EmployeeRedisRepository employeeRepository,
            CursorCodec cursorCodec
    ) {

        this.employeeRepository = employeeRepository;
        this.cursorCodec = cursorCodec;
    }

    @Transactional(readOnly = true)
    public EmployeeScrollResponse loadWindow(
            Long lastSeenId,
            String department
    ) {

        // Step 1: Create keyset position

        KeysetScrollPosition position;

        if (lastSeenId == null) {

            position = ScrollPosition.keyset();

        } else {

            position = ScrollPosition.forward(
                    Map.of("id", lastSeenId)
            );
        }

        // Step 2: Fetch Window from repository

        Window<EmployeeRedis> employeeWindow;

        if (department == null) {

            employeeWindow =
                    employeeRepository.findFirst100ByOrderByIdAsc(
                            position
                    );

        } else {

            employeeWindow =
                    employeeRepository
                            .findFirst100ByDepartmentIgnoreCaseOrderByIdAsc(
                                    department,
                                    position
                            );
        }

        // Step 3: Check if next window exists

        boolean hasNext = employeeWindow.hasNext();

        // Step 4: Generate next cursor from the last returned record

        String nextCursor = null;

        if (hasNext && !employeeWindow.isEmpty()) {

            ScrollPosition nextPosition =
                    employeeWindow.positionAt(
                            employeeWindow.size() - 1
                    );

            if (!(nextPosition instanceof KeysetScrollPosition keyset)) {

                throw new IllegalStateException(
                        "Expected a keyset scroll position"
                );
            }

            Object idValue = keyset.getKeys().get("id");

            if (!(idValue instanceof Number id)) {

                throw new IllegalStateException(
                        "Unable to extract ID from scroll position"
                );
            }

            nextCursor = cursorCodec.encode(
                    id.longValue(),
                    department
            );
        }

        // Step 5: Convert entities to DTO

        List<EmployeeRedisResponse> content =
                employeeWindow.getContent()
                        .stream()
                        .map(EmployeeRedisResponse::from)
                        .toList();

        // Step 6: Return response

        return new EmployeeScrollResponse(
                content,
                nextCursor,
                hasNext,
                WINDOW_SIZE,
                content.size()
        );
    }
}
