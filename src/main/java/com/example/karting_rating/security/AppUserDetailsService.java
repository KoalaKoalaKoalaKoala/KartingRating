package com.example.karting_rating.security;

import com.example.karting_rating.user.AppUser;
import com.example.karting_rating.user.AppUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Tells Spring Security how to find a user; Spring compares the password itself. */
@Service
class AppUserDetailsService implements UserDetailsService {

	private final AppUserRepository users;

	AppUserDetailsService(AppUserRepository users) {
		this.users = users;
	}

	@Override
	public UserDetails loadUserByUsername(String email) {
		AppUser user = users.findByEmail(AppUser.normalizeEmail(email))
			.orElseThrow(() -> new UsernameNotFoundException("User not found"));
		return User.withUsername(user.getEmail())
			.password(user.getPasswordHash())
			.roles(user.getRole().name())
			.build();
	}

}
