package com.bglo.linktracker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.bglo.linktracker.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc // lets us send fake HTTP requests without a real server
class AuthTests {

	@Autowired MockMvc mvc;
	@Autowired UserRepository users;

	// Start every test with an empty table
	@BeforeEach
	void clean() {
		users.deleteAll();
	}

	// csrf() adds a valid CSRF token, like our React code does
	private ResultActions register(String username, String password) throws Exception {
		return mvc.perform(post("/api/auth/register").with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password)));
	}

	private ResultActions login(String username, String password) throws Exception {
		return mvc.perform(post("/api/auth/login").with(csrf())
				.param("username", username).param("password", password));
	}

	@Test
	void storesHashNotPassword() throws Exception {
		register("alice", "password1").andExpect(status().isCreated());
		// BCrypt hashes always start with "$2"
		assertThat(users.findByUsername("alice").orElseThrow().getPassword())
				.startsWith("$2").doesNotContain("password1");
	}

	@Test
	void rejectsBadRegistrations() throws Exception {
		register("alice", "short12").andExpect(status().isBadRequest());
		register("not a username", "password1").andExpect(status().isBadRequest());
		register("alice", "é".repeat(40)).andExpect(status().isBadRequest()); // 80 bytes
		register("alice", "password1").andExpect(status().isCreated());
		register("Alice", "password2").andExpect(status().isConflict());
	}

	@Test
	void loginThenLogout() throws Exception {
		register("alice", "password1");
		mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
		login("alice", "wrong-password").andExpect(status().isUnauthorized());

		var session = (MockHttpSession) login("alice", "password1")
				.andExpect(status().isNoContent()).andReturn().getRequest().getSession();
		mvc.perform(get("/api/auth/me").session(session))
				.andExpect(status().isOk()).andExpect(jsonPath("$.username").value("alice"));

		mvc.perform(post("/api/auth/logout").with(csrf()).session(session))
				.andExpect(status().isNoContent());
		assertThat(session.isInvalid()).isTrue();
	}
}