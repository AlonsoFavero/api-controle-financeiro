
package com.example.apicontrolefinanceiro.controller;

import com.example.apicontrolefinanceiro.repository.DespesaRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class CategoriaControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    DespesaRepository despesaRepository;

    private String token;

    @BeforeEach
    void autenticarUsuario() throws Exception {

        String email = "teste-" + UUID.randomUUID() + "@email.com";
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

        MvcResult resultadoLogin = mockMvc.perform(
                post("/auth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "%s",
                                    "senha": "%s"
                                }
                                """.formatted(email, senha))
        ).andExpect(status().isOk()).andReturn();

        String resposta = resultadoLogin.getResponse().getContentAsString();
        token = JsonPath.read(resposta, "$.token");
    }

    private MockHttpServletRequestBuilder autenticado(
            MockHttpServletRequestBuilder requisicao) {
        return requisicao.header("Authorization", "Bearer " + token);
    }

    @Test
    void deveListarCategorias() throws Exception {

        mockMvc.perform(
                autenticado(post("/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nome": "Alimentação"
                                }
                                """))
        ).andExpect(status().isCreated());

        mockMvc.perform(
                        autenticado(get("/categorias"))
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.nome == 'Alimentação')]").exists());
    }

    @Test
    void deveCadastrarCategoria() throws Exception {

        mockMvc.perform(
                autenticado(post("/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nome": "Alimentação"
                                }
                                """))
        ).andExpect(status().isCreated());
    }

    @Test
    void deveRejeitarCategoriaSemNome() throws Exception {

        mockMvc.perform(
                autenticado(post("/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nome": ""
                                }
                                """))
        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornarDadosDaCategoria() throws Exception {

        mockMvc.perform(
                        autenticado(post("/categorias")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "nome": "Transporte"
                                }
                                """))
                ).andExpect(status().isCreated())
                .andExpect(content().json("""
                        {"nome":"Transporte"}
                        """));
    }

    @Test
    void deveBuscarCategoriaPorId() throws Exception {

        MvcResult resultado = mockMvc.perform(
                autenticado(post("/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nome": "Lazer"
                                }
                                """))
        ).andExpect(status().isCreated()).andReturn();

        String resposta = resultado.getResponse().getContentAsString();
        Number idNumero = JsonPath.read(resposta, "$.id");
        Long id = idNumero.longValue();

        mockMvc.perform(
                        autenticado(get("/categorias/{id}", id))
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Lazer"));
    }

    @Test
    void deveAtualizarCategoria() throws Exception {

        MvcResult resultado = mockMvc.perform(
                autenticado(post("/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nome": "Lazer"
                                }
                                """))
        ).andExpect(status().isCreated()).andReturn();

        String resposta = resultado.getResponse().getContentAsString();
        Number idNumero = JsonPath.read(resposta, "$.id");
        Long id = idNumero.longValue();

        mockMvc.perform(
                        autenticado(put("/categorias/{id}", id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "nome": "Entretenimento"
                                }
                                """))
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Entretenimento"));
    }

    @Test
    void deveExcluirCategoria() throws Exception {

        MvcResult resultado = mockMvc.perform(
                autenticado(post("/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nome": "Lazer"
                                }
                                """))
        ).andExpect(status().isCreated()).andReturn();

        String resposta = resultado.getResponse().getContentAsString();
        Number idNumero = JsonPath.read(resposta, "$.id");
        Long id = idNumero.longValue();

        mockMvc.perform(
                autenticado(delete("/categorias/{id}", id))
        ).andExpect(status().isNoContent());
    }

    @Test
    void deveImpedirExclusaoDeCategoriaComDespesasVinculadas() throws Exception {
        String resposta = mockMvc.perform(
                        autenticado(post("/categorias")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {"nome": "Contas"}
                            """))
                ).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = ((Number) JsonPath.read(resposta, "$.id")).longValue();

        mockMvc.perform(
                autenticado(post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "descricao": "Conta de energia",
                                "valor": 150.50,
                                "data": "2026-11-07",
                                "categoriaId": %d
                            }
                            """.formatted(id)))
        ).andExpect(status().isCreated());

        mockMvc.perform(
                autenticado(delete("/categorias/{id}", id))
        ).andExpect(status().isConflict());
    }
}
