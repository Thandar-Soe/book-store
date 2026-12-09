package com.example.book.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.example.book.service.CustomUserDetailsService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	private final CustomUserDetailsService userDetailsService;

	public SecurityConfig(CustomUserDetailsService userDetailsService) {
		this.userDetailsService = userDetailsService;
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.userDetailsService(userDetailsService).csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/login", "/register", "/forgot-password", "/reset-password", "/css/**", "/js/**", "/images/**", "/uploads/**")
						.permitAll().requestMatchers("/admin/**").hasRole("ADMIN")
						.requestMatchers("/books", "/cart/**", "/orders/**", "/addresses/**", "/payment/**").hasRole("USER")
						.requestMatchers("/admin/locations/**").hasRole("ADMIN")
						.requestMatchers("/api/locations/import").hasRole("ADMIN")
						// REST API permissions
						.requestMatchers(HttpMethod.GET, "/api/books/**").hasAnyRole("ADMIN", "USER")
						.requestMatchers("/api/books/**").hasRole("ADMIN")
						.anyRequest().authenticated())
				.formLogin(form -> form.loginPage("/login").successHandler((request, response, authentication) -> {
					String destination = authentication.getAuthorities().stream()
							.anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()))
							? "/admin/books"
							: "/books";
					response.sendRedirect(request.getContextPath() + destination);
				}).permitAll())
				.httpBasic(Customizer.withDefaults())
				.logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll());

		return http.build();
	}
}