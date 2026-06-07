package org.example.ex_01.security;

import lombok.RequiredArgsConstructor;
import org.example.ex_01.entity.Employee;
import org.example.ex_01.repository.EmployeeRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService
        implements UserDetailsService {

    private final EmployeeRepository employeeRepository;

    @Override
    public UserDetails loadUserByUsername(@NonNull String username)
            throws UsernameNotFoundException {

        Employee employee =
                employeeRepository.findByUsername(username)
                        .orElseThrow();

        List<GrantedAuthority> authorities =
                employee.getRoles()
                        .stream()
                        .map(role -> new SimpleGrantedAuthority(role.getName()))
                        .collect(Collectors.toList());

        return User.withUsername(employee.getUsername())
                .password(employee.getPassword())
                .disabled(!employee.isActive())
                .authorities(authorities)
                .build();
    }
}
