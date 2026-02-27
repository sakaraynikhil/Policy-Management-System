package policyManagementSystem.policy_management.Entity;

import jakarta.persistence.*;
import policyManagementSystem.policy_management.Entity.AppUser;
import policyManagementSystem.policy_management.enums.ApplicationStatus;

import java.security.Policy;
import java.time.LocalDateTime;

@Entity
@Table(name = "applied_policies")
public class AppliedPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long appliedPolicyId;

    @ManyToOne(optional = false)
    private AppUser user;

    @ManyToOne(optional = false)
    private Policy policy;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;

    private LocalDateTime appliedAt;

    public Long getAppliedPolicyId() { return appliedPolicyId; }
    public void setAppliedPolicyId(Long appliedPolicyId) { this.appliedPolicyId = appliedPolicyId; }
    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }
    public Policy getPolicy() { return policy; }
    public void setPolicy(Policy policy) { this.policy = policy; }
    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus status) { this.status = status; }
    public LocalDateTime getAppliedAt() { return appliedAt; }
    public void setAppliedAt(LocalDateTime appliedAt) { this.appliedAt = appliedAt; }
}
