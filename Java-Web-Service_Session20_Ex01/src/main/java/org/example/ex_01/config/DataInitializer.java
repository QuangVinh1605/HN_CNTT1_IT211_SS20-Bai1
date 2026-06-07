package org.example.ex_01.config;

import lombok.RequiredArgsConstructor;
import org.example.ex_01.entity.Employee;
import org.example.ex_01.entity.Role;
import org.example.ex_01.repository.EmployeeRepository;
import org.example.ex_01.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.lang.NonNull;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(@NonNull String... args) {
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name("ROLE_ADMIN")
                                .build()
                ));

        roleRepository.findByName("ROLE_EMPLOYEE")
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name("ROLE_EMPLOYEE")
                                .build()
                ));

        employeeRepository.findByUsername("admin")
                .orElseGet(() -> employeeRepository.save(
                        Employee.builder()
                                .username("admin")
                                .password(passwordEncoder.encode("adminpass"))
                                .active(true)
                                .roles(List.of(adminRole))
                                .build()
                ));
    }
}


