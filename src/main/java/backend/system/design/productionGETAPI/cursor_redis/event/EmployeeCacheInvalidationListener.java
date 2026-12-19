package backend.system.design.productionGETAPI.cursor_redis.event;



import backend.system.design.productionGETAPI.cursor_redis.cache.EmployeeScrollCache;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
public class EmployeeCacheInvalidationListener {

    private final EmployeeScrollCache employeeScrollCache;

    public EmployeeCacheInvalidationListener(
            EmployeeScrollCache employeeScrollCache
    ) {

        this.employeeScrollCache = employeeScrollCache;
    }

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handleEmployeeDataChanged(
            EmployeeCursorDataChangedEvent event
    ) {

        // Invalidate cached windows after database commit

        employeeScrollCache.invalidateAll();
    }
}
