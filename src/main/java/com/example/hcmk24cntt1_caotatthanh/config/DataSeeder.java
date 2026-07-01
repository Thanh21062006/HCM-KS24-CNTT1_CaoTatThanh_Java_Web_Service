package com.example.hcmk24cntt1_caotatthanh.config;

import com.example.hcmk24cntt1_caotatthanh.entity.*;
import com.example.hcmk24cntt1_caotatthanh.repository.JobRepository;
import com.example.hcmk24cntt1_caotatthanh.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seed(UserRepository userRepository, JobRepository jobRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            User admin = ensureUser(userRepository, passwordEncoder, "admin", "admin@example.com", "Admin", Role.ADMIN);
            User employer = ensureUser(userRepository, passwordEncoder, "employer", "employer@example.com", "Demo Employer", Role.EMPLOYER);
            ensureUser(userRepository, passwordEncoder, "candidate", "candidate@example.com", "Demo Candidate", Role.CANDIDATE);
            if (jobRepository.count() == 0) {
                Job job = new Job();
                job.setTitle("Java Backend Developer");
                job.setDescription("Build RESTful APIs for recruitment workflows.");
                job.setRequirements("Java 21, Spring Boot, JPA, Security");
                job.setLocation("Ho Chi Minh City");
                job.setDeadline(LocalDate.now().plusDays(30));
                job.setStatus(JobStatus.OPEN);
                job.setEmployer(employer);
                jobRepository.save(job);
            }
        };
    }

    private User ensureUser(UserRepository repository, PasswordEncoder encoder, String username, String email,
                            String fullName, Role role) {
        return repository.findByUsername(username).orElseGet(() -> {
            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setFullName(fullName);
            user.setPassword(encoder.encode("123456"));
            user.setRole(role);
            return repository.save(user);
        });
    }
}
