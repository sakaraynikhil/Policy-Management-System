package policyManagementSystem.policy_management.Repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import policyManagementSystem.policy_management.Entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<policyManagementSystem.policy_management.Entity.Employee> findByEmail(String email);
}
