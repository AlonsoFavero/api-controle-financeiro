
package com.example.apicontrolefinanceiro.controller;

import com.example.apicontrolefinanceiro.model.Categoria;
import com.example.apicontrolefinanceiro.repository.CategoriaRepository;
import com.example.apicontrolefinanceiro.repository.DespesaRepository;
import com.example.apicontrolefinanceiro.repository.ReceitaRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ResumoFinanceiroControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    WebApplicationContext webApplicationContext;

    @Autowired
    DespesaRepository despesaRepository;

    @Autowired
    ReceitaRepository receitaRepository;

    @Autowired
    CategoriaRepository categoriaRepository;

    Long categoriaId;

    @BeforeEach
    void configurarUsuario() throws Exception {

        despesaRepository.deleteAll();
        receitaRepository.deleteAll();

        String email = UUID.randomUUID() + "@teste.com";
        String senha = "Senha123!";

        mockMvc.perform(
                post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nome": "Usuario Teste",
                                    "email": "%s",
                                    "senha": "%s"
                                }
                                """.formatted(email, senha))
        ).andExpect(status().isCreated());

        MvcResult login = mockMvc.perform(
                post("/auth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "%s",
                                    "senha": "%s"
                                }
                                """.formatted(email, senha))
        ).andExpect(status().isOk()).andReturn();

        String resposta = login.getResponse().getContentAsString();
        String token = JsonPath.read(resposta, "$.token");

        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .defaultRequest(get("/")
                        .header("Authorization", "Bearer " + token))
                .build();

        MvcResult categoriaResult = mockMvc.perform(
                post("/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"nome":"Contas"}
                        """)
        ).andExpect(status().isCreated()).andReturn();

        Number id = JsonPath.read(
                categoriaResult.getResponse().getContentAsString(),
                "$.id"
        );

        categoriaId = id.longValue();
    }

    @Test
    void deveRetornarResumoFinanceiro() throws Exception {

        mockMvc.perform(
                post("/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Salário","valor":3000.00,"data":"2026-10-16"}
                                """)
        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Freelance","valor":2000.00,"data":"2026-10-16"}
                                """)
        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Conta de energia","valor":1500.00,"data":"2026-10-16","categoriaId":%d}
                                """.formatted(categoriaId))
        ).andExpect(status().isCreated());

        mockMvc.perform(
                        get("/resumo")
                                .param("inicio", "2026-10-01")
                                .param("fim", "2026-10-31")
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalReceitas").value(5000.00))
                .andExpect(jsonPath("$.totalDespesas").value(1500.00))
                .andExpect(jsonPath("$.saldo").value(3500.00));
    }
}
