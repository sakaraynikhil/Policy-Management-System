package policyManagementSystem.policy_management.config;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import policyManagementSystem.policy_management.Entity.Employee;
import policyManagementSystem.policy_management.Entity.Policy;
import policyManagementSystem.policy_management.Repository.EmployeeRepository;
import policyManagementSystem.policy_management.Repository.PolicyRepository;
import policyManagementSystem.policy_management.enums.EmployeeRole;

@Component
public class DataInitializer implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;
    private final PolicyRepository policyRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(EmployeeRepository employeeRepository, PolicyRepository policyRepository, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.policyRepository = policyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        employeeRepository.findByEmail("admin@policy.com").orElseGet(() -> {
            Employee admin = new Employee();
            admin.setFirstName("System");
            admin.setLastName("Admin");
            admin.setEmail("admin@policy.com");
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setRole(EmployeeRole.ADMIN);
            return employeeRepository.save(admin);
        });

        if (policyRepository.count() == 0) {
            Policy health = new Policy();
            health.setPolicyName("Comprehensive Health Plan");
            health.setDescription("Covers hospitalization, surgeries, and annual preventive checkups for family members.");
            health.setPremiumAmount(new BigDecimal("12999"));
            health.setTenureYears(1);

            Policy life = new Policy();
            life.setPolicyName("Life Shield Plus");
            life.setDescription("Long-term life insurance with accidental death rider and wealth creation benefits.");
            life.setPremiumAmount(new BigDecimal("18999"));
            life.setTenureYears(20);

            Policy vehicle = new Policy();
            vehicle.setPolicyName("Smart Motor Protect");
            vehicle.setDescription("Third-party and own-damage coverage for private vehicles, with roadside assistance.");
            vehicle.setPremiumAmount(new BigDecimal("6999"));
            vehicle.setTenureYears(1);

            policyRepository.saveAll(List.of(health, life, vehicle));
        }
    }
}
