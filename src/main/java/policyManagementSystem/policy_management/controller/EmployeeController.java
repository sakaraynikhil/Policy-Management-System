package policyManagementSystem.policy_management.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import policyManagementSystem.policy_management.Entity.AppliedPolicy;
import policyManagementSystem.policy_management.Entity.Employee;
import policyManagementSystem.policy_management.Repository.AppliedPolicyRepository;
import policyManagementSystem.policy_management.Repository.EmployeeRepository;
import policyManagementSystem.policy_management.enums.ApplicationStatus;
import policyManagementSystem.policy_management.enums.EmployeeRole;
import policyManagementSystem.policy_management.security.JwtService;

@Controller
@RequestMapping("/employee")
public class EmployeeController {

    private final EmployeeRepository employeeRepository;
    private final AppliedPolicyRepository appliedPolicyRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public EmployeeController(EmployeeRepository employeeRepository, AppliedPolicyRepository appliedPolicyRepository,
                              PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.employeeRepository = employeeRepository;
        this.appliedPolicyRepository = appliedPolicyRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "employee-login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password, HttpServletResponse response, Model model) {
        Employee employee = employeeRepository.findByEmail(email).orElse(null);
        if (employee == null || !passwordEncoder.matches(password, employee.getPassword())) {
            model.addAttribute("error", "Invalid credentials");
            return "employee-login";
        }

        String token = jwtService.generateToken(employee.getEmail(), employee.getRole().name());
        Cookie cookie = new Cookie("EMP_TOKEN", token);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(4 * 60 * 60);
        response.addCookie(cookie);

        if (employee.getRole() == EmployeeRole.ADMIN) {
            return "redirect:/employee/admin/dashboard";
        }
        return "redirect:/employee/member/dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("EMP_TOKEN", "");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        return "redirect:/";
    }

    @GetMapping("/member/dashboard")
    public String memberDashboard(Authentication authentication, Model model) {
        model.addAttribute("employee", getCurrentEmployee(authentication));
        model.addAttribute("applications", appliedPolicyRepository.findAll());
        return "employee-member-dashboard";
    }

    @PostMapping("/member/application/{id}/status")
    public String updateApplication(@PathVariable Long id, @RequestParam ApplicationStatus status) {
        AppliedPolicy policy = appliedPolicyRepository.findById(id).orElseThrow();
        policy.setStatus(status);
        appliedPolicyRepository.save(policy);
        return "redirect:/employee/member/dashboard";
    }

    @GetMapping("/member/update")
    public String memberUpdatePage(Authentication authentication, Model model) {
        model.addAttribute("employee", getCurrentEmployee(authentication));
        return "employee-update";
    }

    @PostMapping("/member/update")
    public String memberUpdate(@ModelAttribute Employee form, Authentication authentication) {
        Employee employee = getCurrentEmployee(authentication);
        employee.setFirstName(form.getFirstName());
        employee.setLastName(form.getLastName());
        employeeRepository.save(employee);
        return "redirect:/employee/member/dashboard";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Authentication authentication, Model model) {
        model.addAttribute("employee", getCurrentEmployee(authentication));
        model.addAttribute("employees", employeeRepository.findAll());
        model.addAttribute("newEmployee", new Employee());
        return "employee-admin-dashboard";
    }

    @PostMapping("/admin/employees/add")
    public String addEmployee(@ModelAttribute("newEmployee") Employee employee) {
        employee.setPassword(passwordEncoder.encode(employee.getPassword()));
        employeeRepository.save(employee);
        return "redirect:/employee/admin/dashboard";
    }

    @PostMapping("/admin/employees/delete/{id}")
    public String deleteEmployee(@PathVariable Long id) {
        employeeRepository.deleteById(id);
        return "redirect:/employee/admin/dashboard";
    }

    @GetMapping("/admin/update")
    public String adminUpdatePage(Authentication authentication, Model model) {
        model.addAttribute("employee", getCurrentEmployee(authentication));
        return "employee-update";
    }

    @PostMapping("/admin/update")
    public String adminUpdate(@ModelAttribute Employee form, Authentication authentication) {
        Employee employee = getCurrentEmployee(authentication);
        employee.setFirstName(form.getFirstName());
        employee.setLastName(form.getLastName());
        employeeRepository.save(employee);
        return "redirect:/employee/admin/dashboard";
    }

    private Employee getCurrentEmployee(Authentication authentication) {
        return employeeRepository.findByEmail(authentication.getName()).orElseThrow();
    }
}
