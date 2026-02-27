package policyManagementSystem.policy_management.Repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import policyManagementSystem.policy_management.Entity.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmail(String email);
}
