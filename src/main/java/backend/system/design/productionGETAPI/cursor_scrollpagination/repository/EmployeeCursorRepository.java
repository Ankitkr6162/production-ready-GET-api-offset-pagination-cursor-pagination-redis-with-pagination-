package backend.system.design.productionGETAPI.cursor_scrollpagination.repository;


import backend.system.design.productionGETAPI.cursor_scrollpagination.entity.EmployeeCursor;
import org.springframework.data.domain.KeysetScrollPosition;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Window;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeCursorRepository
        extends JpaRepository<EmployeeCursor, Long> {

    List<EmployeeCursor> findByIdGreaterThanOrderByIdAsc(
            Long id,
            Pageable pageable
    );

    Window<EmployeeCursor> findFirst5ByOrderByIdAsc(
            KeysetScrollPosition position
    );
}
