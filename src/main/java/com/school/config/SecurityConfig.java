package com.school.config;

import com.school.model.Student;
import com.school.service.SchoolService;
import com.school.repository.AdminRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService accounts(SchoolService service, AdminRepository admins) {
        return login -> {
            if (!login.contains("@")) {
                var admin = admins.findByUsernameIgnoreCase(login)
                        .orElseThrow(() -> new UsernameNotFoundException("Unknown administrator"));
                return User.withUsername(admin.getUsername()).password(admin.getPassword()).roles("ADMIN").build();
            }
            Student student = service.findByEmail(login).filter(Student::isPasswordHashed)
                    .orElseThrow(() -> new UsernameNotFoundException("Unknown student"));
            return User.withUsername(Integer.toString(student.getId()))
                    .password(student.getPassword()).roles("STUDENT").build();
        };
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/send", "/login", "/error", "/portal/**").permitAll()
                .requestMatchers("/dashboard").hasRole("STUDENT")
                .requestMatchers("/list", "/editStudent/**", "/updateStudent", "/deleteStudent/**",
                        "/addcourse", "/add", "/uploads/**").hasRole("ADMIN")
                .anyRequest().denyAll())
            .formLogin(form -> form.loginPage("/login").usernameParameter("email")
                .failureUrl("/login?error")
                .successHandler((request, response, authentication) -> {
                    boolean admin = authentication.getAuthorities().stream()
                            .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
                    response.sendRedirect(request.getContextPath() + (admin ? "/list" : "/dashboard"));
                }))
            .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
            .build();
    }
}
