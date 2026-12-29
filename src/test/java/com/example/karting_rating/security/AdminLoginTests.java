package com.example.karting_rating.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;

import com.example.karting_rating.TestcontainersConfiguration;
import com.example.karting_rating.user.AppUser;
import com.example.karting_rating.user.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = { "app.admin.email=Admin@Example.com", "app.admin.password=correct-horse-battery" })
@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
class AdminLoginTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AppUserRepository users;

	@Autowired
	private FirstAdminInitializer initializer;

	@Test
	void adminLogsInRegardlessOfEmailCase() throws Exception {
		mockMvc.perform(formLogin().user("ADMIN@example.com").password("correct-horse-battery"))
			.andExpect(authenticated().withUsername("admin@example.com").withRoles("ADMIN"));
	}

	@Test
	void wrongPasswordIsRejected() throws Exception {
		mockMvc.perform(formLogin().user("admin@example.com").password("wrong")).andExpect(unauthenticated());
	}

	@Test
	void onlyThePasswordHashIsStored() {
		AppUser admin = users.findByEmail("admin@example.com").orElseThrow();

		assertThat(admin.getPasswordHash()).startsWith("{bcrypt}").doesNotContain("correct-horse-battery");
	}

	@Test
	void restartDoesNotCreateAnotherAdminOrChangeThePassword() {
		String hashBefore = users.findByEmail("admin@example.com").orElseThrow().getPasswordHash();

		initializer.run(new DefaultApplicationArguments());

		assertThat(users.count()).isEqualTo(1);
		assertThat(users.findByEmail("admin@example.com").orElseThrow().getPasswordHash()).isEqualTo(hashBefore);
	}

}
