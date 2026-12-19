package backend.system.design.productionGETAPI.cursor_redis.entity;

import jakarta.persistence.*;


@Entity
@Table(name = "employees_redis", indexes = {@Index(name = "idx_employee_redis_department_id", columnList = "department,id")})
public class EmployeeRedis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 100)
    private String department;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    public EmployeeRedis() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
