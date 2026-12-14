package com.sgms.config;

import com.sgms.user.Role;
import com.sgms.user.RoleRepository;
import com.sgms.user.User;
import com.sgms.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class DataInitializer {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner seedAdmin(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder encoder) {
        return args -> {
            // Ensure roles exist (in case migration was altered)
            for (String r : new String[]{"ADMINISTRATOR","CHAIRPERSON","SECRETARY","TREASURER","MEMBER"}) {
                roleRepository.findByName(r).orElseGet(() -> {
                    Role role = new Role();
                    role.setName(r);
                    role.setDescription(r);
                    return roleRepository.save(role);
                });
            }

            boolean hasAdmin = userRepository.existsByRoles_Name("ADMINISTRATOR");
            if (!hasAdmin) {
                Role adminRole = roleRepository.findByName("ADMINISTRATOR").orElseThrow();
                User admin = new User();
                admin.setEmail("admin@sgms.local");
                admin.setFullName("System Administrator");
                admin.setPhone("0000000000");
                admin.setPasswordHash(encoder.encode("Admin@12345"));
                admin.setActive(true);
                admin.setMustChangePassword(true);
                admin.setRoles(Set.of(adminRole));
                userRepository.save(admin);
                log.warn("Seeded default admin admin@sgms.local (password: Admin@12345). Change it immediately.");
            }
        };
    }
}
