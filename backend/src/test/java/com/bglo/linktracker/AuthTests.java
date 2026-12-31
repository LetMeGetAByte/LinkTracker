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

import com.bglo.linktracker.repository.UsersRepo;

@SpringBootTest
@AutoConfigureMockMvc // lets us send fake HTTP requests without a real server
class AuthTests {

	@Autowired MockMvc mvc;
	@Autowired UsersRepo users;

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
		assertThat(users.findByUsername("alice").orElseThrow().getPasswordHash())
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

	// Logs in and returns the session, so a test can act as that device
	private MockHttpSession loginSession(String username, String password) throws Exception {
		return (MockHttpSession) login(username, password)
				.andExpect(status().isNoContent()).andReturn().getRequest().getSession();
	}

	private ResultActions changePassword(MockHttpSession session, String current, String next) throws Exception {
		return mvc.perform(post("/api/auth/change-password").with(csrf()).session(session)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"currentPassword\":\"%s\",\"newPassword\":\"%s\"}".formatted(current, next)));
	}

	private ResultActions deleteAccount(MockHttpSession session, String password) throws Exception {
		return mvc.perform(post("/api/auth/delete-account").with(csrf()).session(session)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"password\":\"%s\"}".formatted(password)));
	}

	@Test
	void changesPasswordAndLogsOutOtherDevices() throws Exception {
		register("alice", "password1").andExpect(status().isCreated());
		var laptop = loginSession("alice", "password1");
		var phone = loginSession("alice", "password1");

		changePassword(laptop, "password1", "password2").andExpect(status().isNoContent());

		// The device that made the change stays logged in, the other doesn't
		mvc.perform(get("/api/auth/me").session(laptop)).andExpect(status().isOk());
		mvc.perform(get("/api/auth/me").session(phone)).andExpect(status().isUnauthorized());

		login("alice", "password1").andExpect(status().isUnauthorized());
		login("alice", "password2").andExpect(status().isNoContent());
	}

	@Test
	void rejectsBadPasswordChanges() throws Exception {
		register("alice", "password1").andExpect(status().isCreated());
		var session = loginSession("alice", "password1");

		changePassword(session, "wrong-password", "password2").andExpect(status().isBadRequest());
		changePassword(session, "password1", "short12").andExpect(status().isBadRequest());

		// The original password still works
		login("alice", "password1").andExpect(status().isNoContent());
	}

	@Test
	void deletesAccountAndLogsOutEverywhere() throws Exception {
		register("alice", "password1").andExpect(status().isCreated());
		register("bob", "password1").andExpect(status().isCreated());
		var laptop = loginSession("alice", "password1");
		var phone = loginSession("alice", "password1");

		deleteAccount(laptop, "password1").andExpect(status().isNoContent());

		assertThat(users.existsByUsername("alice")).isFalse();
		assertThat(users.existsByUsername("bob")).isTrue(); // only alice is gone
		assertThat(laptop.isInvalid()).isTrue();
		mvc.perform(get("/api/auth/me").session(phone)).andExpect(status().isUnauthorized());
		login("alice", "password1").andExpect(status().isUnauthorized());
	}

	@Test
	void wrongPasswordDoesNotDeleteAccount() throws Exception {
		register("alice", "password1").andExpect(status().isCreated());
		var session = loginSession("alice", "password1");

		deleteAccount(session, "wrong-password").andExpect(status().isBadRequest());

		assertThat(users.existsByUsername("alice")).isTrue();
		mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk());
	}
}
