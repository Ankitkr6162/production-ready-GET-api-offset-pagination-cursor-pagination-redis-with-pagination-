package backend.system.design.productionGETAPI.offsetpagination_advance.specification;

import backend.system.design.productionGETAPI.offsetpagination_advance.dto.EmployeeSearchCriteria;
import backend.system.design.productionGETAPI.offsetpagination_advance.entity.EmployeeAdvance;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EmployeeSpecification {

    public static Specification<EmployeeAdvance> filter(EmployeeSearchCriteria criteria) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // 1. Search by employee name or email

            if (criteria.getQ() != null && !criteria.getQ().trim().isEmpty()) {

                String searchText = escapeLike(criteria.getQ().trim().toLowerCase(Locale.ROOT));

                String pattern = "%" + searchText + "%";

                Predicate namePredicate = cb.like(cb.lower(root.get("name")), pattern, '\\');

                Predicate emailPredicate = cb.like(cb.lower(root.get("email")), pattern, '\\');

                predicates.add(cb.or(namePredicate, emailPredicate));
            }

            // 2. Filter by department

            if (criteria.getDepartment() != null && !criteria.getDepartment().trim().isEmpty()) {

                predicates.add(cb.equal(cb.lower(root.get("department")), criteria.getDepartment().trim().toLowerCase(Locale.ROOT)));
            }

            // 3. Minimum salary filter

            if (criteria.getMinSalary() != null) {

                predicates.add(cb.greaterThanOrEqualTo(root.<java.math.BigDecimal>get("salary"), criteria.getMinSalary()));
            }

            // 4. Maximum salary filter

            if (criteria.getMaxSalary() != null) {

                predicates.add(cb.lessThanOrEqualTo(root.<java.math.BigDecimal>get("salary"), criteria.getMaxSalary()));
            }

            // 5. Active employee filter

            if (criteria.getActive() != null) {

                predicates.add(cb.equal(root.get("active"), criteria.getActive()));
            }

            // 6. Created date from filter

            if (criteria.getCreatedFrom() != null) {

                LocalDateTime fromDate = criteria.getCreatedFrom().atStartOfDay();

                predicates.add(cb.greaterThanOrEqualTo(root.<LocalDateTime>get("createdAt"), fromDate));
            }

            // 7. Created date to filter

            if (criteria.getCreatedTo() != null) {

                LocalDateTime toDateExclusive = criteria.getCreatedTo().plusDays(1).atStartOfDay();

                predicates.add(cb.lessThan(root.<LocalDateTime>get("createdAt"), toDateExclusive));
            }

            // Combine all conditions using AND

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static String escapeLike(String value) {

        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
