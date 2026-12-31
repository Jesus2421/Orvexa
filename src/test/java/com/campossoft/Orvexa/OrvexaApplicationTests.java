package com.campossoft.orvexa;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest
@Transactional
@WithMockUser
class OrvexaApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private EntityManager entityManager;

	@Test
	void organizationCrudPersistsAcrossRequests() throws Exception {
		String taxId = "T" + java.util.UUID.randomUUID()
				.toString().replace("-", "").substring(0, 20);
		MvcResult createResult = mockMvc.perform(post("/api/organizations")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Organizacion de prueba","taxId":"%s"}
								""".formatted(taxId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("ACTIVE"))
				.andReturn();

		String location = createResult.getResponse().getHeader("Location");
		assertNotNull(location);
		String id = location.substring(location.lastIndexOf('/') + 1);

		entityManager.clear();
		mockMvc.perform(get("/api/organizations/{id}", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Organizacion de prueba"));

		mockMvc.perform(put("/api/organizations/{id}", id)
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Organizacion actualizada","taxId":"%s","status":"ACTIVE"}
								""".formatted(taxId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Organizacion actualizada"));

		entityManager.clear();
		mockMvc.perform(patch("/api/organizations/{id}/status", id)
						.with(csrf())
						.param("status", "SUSPENDED"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("SUSPENDED"));

		entityManager.clear();
		mockMvc.perform(get("/api/organizations/{id}", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Organizacion actualizada"))
				.andExpect(jsonPath("$.status").value("SUSPENDED"));
	}

	@Test
	void createRejectsBlankOrganizationName() throws Exception {
		mockMvc.perform(post("/api/organizations")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":" ","taxId":null}
								"""))
				.andExpect(status().isBadRequest());
	}
}
