package policyManagementSystem.policy_management.controller;


import java.time.LocalDateTime;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import policyManagementSystem.policy_management.Entity.AppUser;
import policyManagementSystem.policy_management.Entity.AppliedPolicy;
import policyManagementSystem.policy_management.Entity.Policy;
import policyManagementSystem.policy_management.Repository.AppUserRepository;
import policyManagementSystem.policy_management.Repository.AppliedPolicyRepository;
import policyManagementSystem.policy_management.Repository.PolicyRepository;
import policyManagementSystem.policy_management.enums.ApplicationStatus;

@Controller
@RequestMapping("/user")
public class UserController {

    private final AppUserRepository appUserRepository;
    private final PolicyRepository policyRepository;
    private final AppliedPolicyRepository appliedPolicyRepository;
    private final PasswordEncoder passwordEncoder;
    private Policy apolicy;

    public UserController(AppUserRepository appUserRepository, PolicyRepository policyRepository,
                          AppliedPolicyRepository appliedPolicyRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.policyRepository = policyRepository;
        this.appliedPolicyRepository = appliedPolicyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new AppUser());
        return "user-register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("user") AppUser user, Model model) {
        if (appUserRepository.findByEmail(user.getEmail()).isPresent()) {
            model.addAttribute("error", "Email already exists");
            return "user-register";
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        appUserRepository.save(user);
        return "redirect:/user/login?registered";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "user-login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        AppUser user = currentUser(authentication);
        model.addAttribute("user", user);
        model.addAttribute("appliedPolicies", appliedPolicyRepository.findByUser(user));
        return "user-dashboard";
    }

    @GetMapping("/policies")
    public String policies(Authentication authentication, Model model) {
        model.addAttribute("user", currentUser(authentication));
        model.addAttribute("policies", policyRepository.findAll());
        return "user-policies";
    }

    @PostMapping("/apply/{policyId}")
    public String applyPolicy(@PathVariable Long policyId, Authentication authentication) {
        AppUser user = currentUser(authentication);
        apolicy  = policyRepository.findById(policyId).orElseThrow();

        AppliedPolicy appliedPolicy = new AppliedPolicy();
        appliedPolicy.setUser(user);
        appliedPolicy.setPolicy(apolicy);
        appliedPolicy.setStatus(ApplicationStatus.PENDING);
        appliedPolicy.setAppliedAt(LocalDateTime.now());
        appliedPolicyRepository.save(appliedPolicy);

        return "redirect:/user/dashboard";
    }

    @GetMapping("/update")
    public String updatePage(Authentication authentication, Model model) {
        model.addAttribute("user", currentUser(authentication));
        return "user-update";
    }

    @PostMapping("/update")
    public String update(@ModelAttribute AppUser form, Authentication authentication) {
        AppUser user = currentUser(authentication);
        user.setFirstName(form.getFirstName());
        user.setLastName(form.getLastName());
        user.setDob(form.getDob());
        appUserRepository.save(user);
        return "redirect:/user/dashboard";
    }

    private AppUser currentUser(Authentication authentication) {
        return appUserRepository.findByEmail(authentication.getName()).orElseThrow();
    }
}
