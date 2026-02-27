package policyManagementSystem.policy_management.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import policyManagementSystem.policy_management.Entity.Policy;

public interface PolicyRepository extends JpaRepository<Policy, Long> {
}
