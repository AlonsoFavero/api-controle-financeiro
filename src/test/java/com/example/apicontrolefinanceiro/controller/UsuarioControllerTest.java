package com.example.apicontrolefinanceiro.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class UsuarioControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void deveCadastrarUsuarioComDadosValidos() throws Exception {

        mockMvc.perform(
                post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Maria\",\"email\":\"maria@email.com\",\"senha\":\"Senha123\"}")
        ).andExpect(status().isCreated());
    }

    @Test
    void deveRejeitarCadastroComEmailInvalido() throws Exception {

        mockMvc.perform(
                post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"João\",\"email\":\"email-invalido\",\"senha\":\"Senha123\"}")
        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroComSenhaCurta() throws Exception {

        mockMvc.perform(
                post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Pedro\",\"email\":\"pedro@email.com\",\"senha\":\"123\"}")
        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroComEmailDuplicado() throws Exception {

        mockMvc.perform(
                post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Maria\",\"email\":\"duplicado@email.com\",\"senha\":\"Senha123\"}")
        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Lucas\",\"email\":\"duplicado@email.com\",\"senha\":\"Senha123\"}")
        ).andExpect(status().isConflict());
    }

    @Test
    void deveRejeitarCadastroComNomeVazio() throws Exception {

        mockMvc.perform(
                post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"email\":\"maria@email.com\",\"senha\":\"Senha123\"}")
        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroComEmailVazio() throws Exception {

        mockMvc.perform(
                post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Maria\",\"email\":\"\",\"senha\":\"Senha123\"}")
        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroComSenhaVazia() throws Exception {

        mockMvc.perform(
                post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Maria\",\"email\":\"maria@email.com\",\"senha\":\"\"}")
        ).andExpect(status().isBadRequest());
    }
}
