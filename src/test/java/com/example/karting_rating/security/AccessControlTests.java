package com.example.karting_rating.security;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.karting_rating.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
class AccessControlTests {

	@Autowired
	private MockMvc mockMvc;

	@ParameterizedTest
	@ValueSource(strings = { "/", "/page-that-does-not-exist-yet" })
	void anonymousUserIsSentToLogin(String path) throws Exception {
		mockMvc.perform(get(path)).andExpect(status().isFound()).andExpect(redirectedUrl("/login"));
	}

	@Test
	void anonymousUserSeesLoginPage() throws Exception {
		mockMvc.perform(get("/login")).andExpect(status().isOk()).andExpect(content().string(containsString("Zaloguj się")));
	}

	@Test
	void wrongPasswordIsRejected() throws Exception {
		mockMvc.perform(post("/login").with(csrf()).param("username", "nobody").param("password", "wrong"))
			.andExpect(redirectedUrl("/login?error"));
	}

	@Test
	void formWithoutCsrfTokenIsRejected() throws Exception {
		mockMvc.perform(post("/login").param("username", "nobody").param("password", "wrong"))
			.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser("admin@example.com")
	void loggedInUserSeesHomePage() throws Exception {
		mockMvc.perform(get("/"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("admin@example.com")));
	}

	@Test
	@WithMockUser(roles = "PARTICIPANT")
	void participantCannotOpenAdminPages() throws Exception {
		mockMvc.perform(get("/admin/anything")).andExpect(status().isForbidden());
		mockMvc.perform(post("/admin/anything").with(csrf())).andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void adminPassesTheAdminRule() throws Exception {
		// 404 and not 403: access is granted, the page just does not exist yet
		mockMvc.perform(get("/admin/anything")).andExpect(status().isNotFound());
	}

}
