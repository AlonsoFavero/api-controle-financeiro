
package com.example.apicontrolefinanceiro.controller;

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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ReceitaControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    WebApplicationContext webApplicationContext;

    @Autowired
    ReceitaRepository receitaRepository;

    @BeforeEach
    void configurarUsuario() throws Exception {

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
    }

    @Test
    void deveCadastrarReceita() throws Exception {

        mockMvc.perform(
                post("/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Conta de energia","valor":5000.00,"data":"2026-11-16"}
                                """)
        ).andExpect(status().isCreated());
    }

    @Test
    void deveListarReceitas() throws Exception {

        mockMvc.perform(
                get("/receitas")
        ).andExpect(status().isOk());
    }

    @Test
    void deveBuscarReceitaPorId() throws Exception {

        MvcResult resultado = mockMvc.perform(
                post("/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Conta de energia","valor":5000.00,"data":"2026-11-16"}
                                """)
        ).andExpect(status().isCreated()).andReturn();

        String resposta = resultado.getResponse().getContentAsString();
        Number idNumero = JsonPath.read(resposta, "$.id");
        Long id = idNumero.longValue();

        mockMvc.perform(
                get("/receitas/{id}", id)
        ).andExpect(status().isOk());
    }

    @Test
    void deveAtualizarReceita() throws Exception {

        MvcResult resultado = mockMvc.perform(
                post("/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Conta de energia","valor":5000.00,"data":"2026-11-16"}
                                """)
        ).andExpect(status().isCreated()).andReturn();

        String resposta = resultado.getResponse().getContentAsString();
        Number idNumero = JsonPath.read(resposta, "$.id");
        Long id = idNumero.longValue();

        mockMvc.perform(
                put("/receitas/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Conta de energia Atualizada","valor":4000.00,"data":"2026-11-17"}
                                """)
        ).andExpect(status().isOk());
    }

    @Test
    void deveExcluirReceita() throws Exception {

        MvcResult resultado = mockMvc.perform(
                post("/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Conta de energia","valor":5000.00,"data":"2026-11-16"}
                                """)
        ).andExpect(status().isCreated()).andReturn();

        String resposta = resultado.getResponse().getContentAsString();
        Number idNumero = JsonPath.read(resposta, "$.id");
        Long id = idNumero.longValue();

        mockMvc.perform(
                delete("/receitas/{id}", id)
        ).andExpect(status().isNoContent());
    }

    @Test
    void deveRejeitarReceitaComDescricaoVazia() throws Exception {

        mockMvc.perform(
                post("/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"  ","valor":5000.00,"data":"2026-11-16"}
                                """)
        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarReceitaComValorNegativo() throws Exception {

        mockMvc.perform(
                post("/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Conta de energia","valor":-5000.00,"data":"2026-11-16"}
                                """)
        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarReceitaComValorZero() throws Exception {

        mockMvc.perform(
                post("/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Conta de energia","valor":0,"data":"2026-11-16"}
                                """)
        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarReceitaSemDescricao() throws Exception {

        mockMvc.perform(
                post("/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":null,"valor":5000.00,"data":"2026-11-16"}
                                """)
        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarReceitaSemValor() throws Exception {

        mockMvc.perform(
                post("/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Conta de energia","valor":null,"data":"2026-11-16"}
                                """)
        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveListarReceitasPorPeriodo() throws Exception {

        mockMvc.perform(
                post("/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Conta de energia","valor":5000.00,"data":"2026-10-16"}
                                """)
        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Conta de energia","valor":5000.00,"data":"2026-11-20"}
                                """)
        ).andExpect(status().isCreated());

        mockMvc.perform(
                get("/receitas/periodo")
                        .param("inicio", "2026-10-01")
                        .param("fim", "2026-10-31")
        ).andExpect(status().isOk());
    }

    @Test
    void deveListarReceitaPorValor() throws Exception {

        mockMvc.perform(
                post("/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Conta de energia","valor":6000.00,"data":"2026-10-16"}
                                """)
        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Conta de energia","valor":5000.00,"data":"2026-11-20"}
                                """)
        ).andExpect(status().isCreated());

        mockMvc.perform(
                get("/receitas/valor")
                        .param("valorMinimo", "5000.00")
                        .param("valorMaximo", "6000.00")
        ).andExpect(status().isOk());
    }

    @Test
    void deveListarReceitasPorValorEPeriodo() throws Exception {

        mockMvc.perform(
                post("/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Conta de energia","valor":3000.00,"data":"2026-11-20"}
                                """)
        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Conta de energia","valor":6000.00,"data":"2026-10-15"}
                                """)
        ).andExpect(status().isCreated());

        mockMvc.perform(
                get("/receitas/filtros")
                        .param("valorMinimo", "1000.00")
                        .param("valorMaximo", "5000.00")
                        .param("inicio", "2026-10-01")
                        .param("fim", "2026-10-31")
        ).andExpect(status().isOk());
    }
}
