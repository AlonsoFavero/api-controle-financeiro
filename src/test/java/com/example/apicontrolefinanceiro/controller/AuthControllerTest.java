package com.example.apicontrolefinanceiro.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void deveRejeitarLoginComEmailInvalido() throws Exception{

        mockMvc.perform(
                post("/auth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"email-invalido\",\"senha\":\"Senha123!\"}")
        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveRealizarLoginComCredenciaisValidas() throws Exception{

        mockMvc.perform(
                post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Carlos\",\"email\":\"carlos@email.com\",\"senha\":\"Senha123\"}")
        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/auth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"carlos@email.com\",\"senha\":\"Senha123\"}")
        ).andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void deveRejeitarLoginComSenhaIncorreta() throws Exception {

        mockMvc.perform(
                post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Carlos\",\"email\":\"carlos.teste2@email.com\",\"senha\":\"Senha123\"}")
        ).andExpect(status().isCreated());

        mockMvc.perform(
                        post("/auth")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"email\":\"carlos.teste2@email.com\",\"senha\":\"Senha224675\"}")
                ).andExpect(status().isForbidden());
    }

    @Test
    void deveRejeitarLoginComEmailNaoCadastrado() throws Exception {

        mockMvc.perform(
                post("/auth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"naoexiste@email.com\",\"senha\":\"Senha123\"}")
        ).andExpect(status().isForbidden());
    }
}
