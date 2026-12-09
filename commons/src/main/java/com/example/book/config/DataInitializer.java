package com.example.book.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.book.domain.Role;
import com.example.book.domain.User;
import com.example.book.repository.BookRepository;
import com.example.book.repository.UserRepository;

@Configuration
@ConditionalOnProperty(name = "app.initialize-data", havingValue = "true", matchIfMissing = true)
public class DataInitializer {

	@Bean
	CommandLineRunner initData(UserRepository userRepository, BookRepository bookRepository,
			PasswordEncoder passwordEncoder) {
		return args -> {
			if (!userRepository.existsByUsername("admin")) {
				User admin = new User("admin", passwordEncoder.encode("admin123"), Role.ADMIN);
				admin.setEnabled(true);
				userRepository.save(admin);
			}
			if (!userRepository.existsByUsername("user")) {
				User regularUser = new User("user", passwordEncoder.encode("user123"), Role.USER);
				regularUser.setEnabled(true);
				userRepository.save(regularUser);
			}
			userRepository.findByUsername("admin").ifPresent(user -> {
				if (user.getEmail() == null) {
					user.setEmail("admin@bookstore.com");
					userRepository.save(user);
				}
			});
			userRepository.findByUsername("user").ifPresent(user -> {
				if (user.getEmail() == null) {
					user.setEmail("user@bookstore.com");
					userRepository.save(user);
				}
			});
		};

	}
}