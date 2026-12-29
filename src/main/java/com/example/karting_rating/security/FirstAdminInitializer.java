package com.example.karting_rating.security;

import com.example.karting_rating.user.AppUser;
import com.example.karting_rating.user.AppUserRepository;
import com.example.karting_rating.user.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/** Creates the first admin at startup. Does nothing once any admin exists. */
@Component
class FirstAdminInitializer implements ApplicationRunner {

	private static final int MIN_PASSWORD_LENGTH = 12;

	private static final Logger log = LoggerFactory.getLogger(FirstAdminInitializer.class);

	private final AdminProperties admin;

	private final AppUserRepository users;

	private final PasswordEncoder passwordEncoder;

	FirstAdminInitializer(AdminProperties admin, AppUserRepository users, PasswordEncoder passwordEncoder) {
		this.admin = admin;
		this.users = users;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (users.existsByRole(Role.ADMIN)) {
			return;
		}
		if (!StringUtils.hasText(admin.email()) || !StringUtils.hasText(admin.password())) {
			log.warn("No admin account exists. Set APP_ADMIN_EMAIL and APP_ADMIN_PASSWORD and restart.");
			return;
		}
		if (admin.password().length() < MIN_PASSWORD_LENGTH) {
			throw new IllegalStateException(
					"APP_ADMIN_PASSWORD must have at least " + MIN_PASSWORD_LENGTH + " characters");
		}
		users.save(new AppUser(admin.email(), passwordEncoder.encode(admin.password()), Role.ADMIN));
		log.info("First admin account created");
	}

}
