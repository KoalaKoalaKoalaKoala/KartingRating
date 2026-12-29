package com.example.karting_rating.security;

import jakarta.servlet.DispatcherType;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(AdminProperties.class)
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http
			.authorizeHttpRequests(requests -> requests
				// Internal dispatches (rendering a view or an error page), not new requests
				.dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
				.requestMatchers("/login", "/css/**", "/actuator/health", "/actuator/health/**").permitAll()
				.requestMatchers("/admin/**").hasRole("ADMIN")
				// Everything not listed above needs a login, including pages added later
				.anyRequest().authenticated())
			.formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/", true))
			.logout(logout -> logout.logoutSuccessUrl("/login?logout"))
			.build();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		// Uses bcrypt and stores the algorithm name with the hash, so it can be changed later
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

}
