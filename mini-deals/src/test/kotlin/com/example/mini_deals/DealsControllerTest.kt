package com.example.mini_deals

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc
@Transactional // Faz rollback automático no fim de cada teste (o P-TESTE desaparece da BD)
class DealsControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @BeforeEach // Equivalente ao @TestSetup do Apex: corre antes de cada @Test
    fun prepararDados() {
        jdbcTemplate.update(
            """
            INSERT INTO commercial_conditions (partner_id, fee_percentage, version, valid_from)
            VALUES ('P-TESTE', 10.0, 1, CURRENT_DATE)
            """
        )
    }

    @Test
    fun `deve devolver 200 OK ao consultar condicoes de um parceiro existente`() {
        mockMvc.perform(get("/v1/partners/P-TESTE/conditions"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.partnerId").value("P-TESTE"))
            .andExpect(jsonPath("$.version").value(1))
    }

    @Test
    fun `deve devolver 409 Conflict quando a baseVersion estiver desatualizada`() {
        val payload = """{"baseVersion": 999, "feePercentage": 15.0}"""

        mockMvc.perform(
            put("/v1/partners/P-TESTE/conditions")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Employee-Email", "teste.automatizado@wellhub.com")
                .content(payload)
        )
            .andExpect(status().isConflict)
    }
}