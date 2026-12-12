package com.colive.config;
import com.colive.repository.UserRepository;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.*;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(jakarta.servlet.DispatcherType.FORWARD, jakarta.servlet.DispatcherType.ERROR).permitAll()
                .requestMatchers("/register", "/login", "/css/**", "/error").permitAll()
                .anyRequest().authenticated())
            .formLogin(login -> login.loginPage("/login").usernameParameter("email")
                .defaultSuccessUrl("/", true).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll())
            .build(); // CSRF remains enabled; every modifying form includes its token.
    }
    @Bean
    UserDetailsService users(UserRepository users) {
        return email -> {
            var user = users.findByEmail(email.trim().toLowerCase(java.util.Locale.ROOT))
                .orElseThrow(() -> new UsernameNotFoundException("Invalid login"));
            return org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
                .password(user.getPassword()).roles("USER").disabled(!user.isStatus()).build();
        };
    }
    // Deliberately direct comparison for this local learning project, not production.
    @Bean @SuppressWarnings("deprecation")
    PasswordEncoder passwordEncoder() { return NoOpPasswordEncoder.getInstance(); }
}
