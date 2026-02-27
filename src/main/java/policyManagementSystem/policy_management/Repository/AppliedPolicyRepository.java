package policyManagementSystem.policy_management.Repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import policyManagementSystem.policy_management.Entity.AppUser;
import policyManagementSystem.policy_management.Entity.AppliedPolicy;

public interface AppliedPolicyRepository extends JpaRepository<AppliedPolicy, Long> {
    List<AppliedPolicy> findByUser(AppUser user);
}
