package com.vitroglass.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vitroglass.backend.model.Usuario;
import com.vitroglass.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
		"app.seed.enabled=true",
		"app.cors.allowed-origins=http://localhost:5173,http://localhost, https://front-end-vitraglass.vercel.app,https://*.vercel.app"
})
class BackendApplicationTests {

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private FilterChainProxy springSecurityFilterChain;

	private MockMvc mockMvc;
	private final ObjectMapper objectMapper = new ObjectMapper();

	@BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context)
				.addFilters(springSecurityFilterChain)
				.build();
	}

	@Test
	void contextLoadsAndPublicStatusEndpointsRespondOk() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado").value("OPERATIVO"));

		mockMvc.perform(get("/actuator/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));
	}

	@Test
	void loginValidCredentialsReturnsJwtAndInvalidReturns401() throws Exception {
		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"correoElectronico\":\"admin@vitroglass.com\",\"contrasena\":\"Admin123!\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.rol").value("ADMIN"))
				.andExpect(jsonPath("$.token", not(emptyOrNullString())));

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"correoElectronico\":\"admin@vitroglass.com\",\"contrasena\":\"wrong-pass\"}"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.status").value(401));

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"correoElectronico\":\"noexiste@vitroglass.com\",\"contrasena\":\"Admin123!\"}"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void inactiveUserCannotLogin() throws Exception {
		if (usuarioRepository.findByCorreoElectronico("inactivo@vitroglass.com").isEmpty()) {
			Usuario inactivo = new Usuario();
			inactivo.setNombres("Usuario");
			inactivo.setApellidos("Inactivo");
			inactivo.setDni("99887766");
			inactivo.setCorreoElectronico("inactivo@vitroglass.com");
			inactivo.setContrasena(passwordEncoder.encode("Clave123!"));
			inactivo.setRol("VENDEDOR");
			inactivo.setEstado("INACTIVO");
			inactivo.setFechaCreacion(LocalDateTime.now());
			usuarioRepository.save(inactivo);
		}

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"correoElectronico\":\"inactivo@vitroglass.com\",\"contrasena\":\"Clave123!\"}"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void rbacEnforcesAdminOnlyOnUsuariosAndCorsAllowsVercel() throws Exception {
		String adminToken = loginAndExtractToken("admin@vitroglass.com", "Admin123!");
		String vendedorToken = loginAndExtractToken("sofia@vitroglass.com", "Vendedor123!");

		mockMvc.perform(get("/api/usuarios"))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/usuarios")
						.header("Authorization", "Bearer " + vendedorToken))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/usuarios")
						.header("Authorization", "Bearer " + adminToken))
				.andExpect(status().isOk());

		mockMvc.perform(options("/api/auth/login")
						.header("Origin", "https://front-end-vitraglass.vercel.app")
						.header("Access-Control-Request-Method", "POST"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "https://front-end-vitraglass.vercel.app"));
	}

	private String loginAndExtractToken(String email, String password) throws Exception {
		MvcResult res = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"correoElectronico\":\"" + email + "\",\"contrasena\":\"" + password + "\"}"))
				.andExpect(status().isOk())
				.andReturn();
		JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
		return json.get("token").asText();
	}
}
