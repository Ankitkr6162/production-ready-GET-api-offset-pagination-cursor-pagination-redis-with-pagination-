package backend.system.design.productionGETAPI.cursor_redis.service;


import backend.system.design.productionGETAPI.cursor_redis.entity.EmployeeRedis;
import backend.system.design.productionGETAPI.cursor_redis.event.EmployeeCursorDataChangedEvent;
import backend.system.design.productionGETAPI.cursor_redis.repository.EmployeeRedisRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeCursorCommandService {

    private final EmployeeRedisRepository repository;

    private final ApplicationEventPublisher eventPublisher;

    public EmployeeCursorCommandService(
            EmployeeRedisRepository repository,
            ApplicationEventPublisher eventPublisher
    ) {

        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void updateDepartment(
            Long employeeId,
            String department
    ) {

        EmployeeRedis employee =
                repository.findById(employeeId)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Employee not found"
                                )
                        );

        employee.setDepartment(department);

        repository.save(employee);

        // Publish event inside the transaction

        eventPublisher.publishEvent(
                new EmployeeCursorDataChangedEvent()
        );
    }
}
