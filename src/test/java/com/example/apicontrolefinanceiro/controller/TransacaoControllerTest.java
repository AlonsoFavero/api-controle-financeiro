package com.example.apicontrolefinanceiro.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TransacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private String obterToken(String email) throws Exception {
        String resposta = mockMvc.perform(post("/auth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "email": "%s",
                        "senha": "Senha123!"
                    }
                    """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return com.jayway.jsonpath.JsonPath
                .parse(resposta).read("$.token");
    }

    @Test
    void deveImpedirOutroUsuarioDeConsultarTransacao() throws Exception {

        // Criar usuário A
        String emailA = "usuarioA" + System.currentTimeMillis() + "@teste.com";

        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "nome": "Usuario A",
                        "email": "%s",
                        "senha": "Senha123!"
                    }
                    """.formatted(emailA)))
                .andExpect(status().isCreated());

        // Autenticar usuário A
        String tokenA = obterToken(emailA);

        // Criar categoria para A
        String categoriaJson = mockMvc.perform(post("/categorias")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "nome": "Alimentação",
                        "descricao": "Categoria de teste"
                    }
                    """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long categoriaId = com.jayway.jsonpath.JsonPath
                .parse(categoriaJson).read("$.id", Long.class);

        // Criar transação para A
        String transacaoJson = mockMvc.perform(post("/transacoes")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "descricao": "Compra de teste",
                        "valor": 100.00,
                        "tipo": "DESPESA",
                        "data": "2026-12-01",
                        "categoriaId": %d
                    }
                    """.formatted(categoriaId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long transacaoId = com.jayway.jsonpath.JsonPath
                .parse(transacaoJson).read("$.id", Long.class);

        // Criar usuário B
        String emailB = "usuarioB" + System.currentTimeMillis() + "@teste.com";

        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "nome": "Usuario B",
                        "email": "%s",
                        "senha": "Senha123!"
                    }
                    """.formatted(emailB)))
                .andExpect(status().isCreated());

        // Autenticar usuário B
        String tokenB = obterToken(emailB);

        // B tenta consultar a transação de A
        mockMvc.perform(get("/transacoes/" + transacaoId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());
    }

@Test
    void deveImpedirOutroUsuarioDeAtualizarTransacao() throws Exception{

    String emailA = "usuarioA" + System.currentTimeMillis() + "@teste.com";

    mockMvc.perform(post("/usuarios")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                    {
                        "nome": "Usuario A",
                        "email": "%s",
                        "senha": "Senha123!"
                    }
                    """.formatted(emailA)))
            .andExpect(status().isCreated());

    String tokenA = obterToken(emailA);

    String categoriaJson = mockMvc.perform(post("/categorias")
                    .header("Authorization", "Bearer " + tokenA)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                    {
                        "nome": "Alimentação",
                        "descricao": "Categoria de teste"
                    }
                    """))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    Long categoriaId = com.jayway.jsonpath.JsonPath
            .parse(categoriaJson).read("$.id", Long.class);

    // Criar transação para A
    String transacaoJson = mockMvc.perform(post("/transacoes")
                    .header("Authorization", "Bearer " + tokenA)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                    {
                        "descricao": "Compra de teste",
                        "valor": 100.00,
                        "tipo": "DESPESA",
                        "data": "2026-12-01",
                        "categoriaId": %d
                    }
                    """.formatted(categoriaId)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    Long transacaoId = com.jayway.jsonpath.JsonPath
            .parse(transacaoJson).read("$.id", Long.class);

    String emailB = "usuarioB" + System.currentTimeMillis() + "@teste.com";

    mockMvc.perform(post("/usuarios")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                    {
                        "nome": "Usuario B",
                        "email": "%s",
                        "senha": "Senha123!"
                    }
                    """.formatted(emailB)))
            .andExpect(status().isCreated());

    // Autenticar usuário B
    String tokenB = obterToken(emailB);

    // Usuário B tenta atualizar a transação de A
    mockMvc.perform(put("/transacoes/{id}", transacaoId)
                    .header("Authorization", "Bearer " + tokenB)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                    {
                        "descricao": "Tentativa de alteração",
                        "valor": 200.00,
                        "tipo": "DESPESA",
                        "data": "2026-12-01",
                        "categoriaId": %d
                    }
                    """.formatted(categoriaId)))
            .andExpect(status().isNotFound());
}

    @Test
    void deveImpedirOutroUsuarioDeExcluirTransacao() throws Exception {

        String emailA = "usuarioA" + System.currentTimeMillis() + "@teste.com";

        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "nome": "Usuario A",
                        "email": "%s",
                        "senha": "Senha123!"
                    }
                    """.formatted(emailA)))
                .andExpect(status().isCreated());

        String tokenA = obterToken(emailA);

        String categoriaJson = mockMvc.perform(post("/categorias")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "nome": "Alimentação",
                        "descricao": "Categoria de teste"
                    }
                    """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long categoriaId = com.jayway.jsonpath.JsonPath
                .parse(categoriaJson).read("$.id", Long.class);

        String transacaoJson = mockMvc.perform(post("/transacoes")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "descricao": "Compra de teste",
                        "valor": 100.00,
                        "tipo": "DESPESA",
                        "data": "2026-12-01",
                        "categoriaId": %d
                    }
                    """.formatted(categoriaId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long transacaoId = com.jayway.jsonpath.JsonPath
                .parse(transacaoJson).read("$.id", Long.class);

        String emailB = "usuarioB" + System.currentTimeMillis() + "@teste.com";

        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "nome": "Usuario B",
                        "email": "%s",
                        "senha": "Senha123!"
                    }
                    """.formatted(emailB)))
                .andExpect(status().isCreated());

        String tokenB = obterToken(emailB);

        mockMvc.perform(delete("/transacoes/{id}", transacaoId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());
    }

    @Test
    void devePermitirUsuarioConsultarSuaPropriaTransacao() throws Exception {

        String email = "usuario" + System.currentTimeMillis() + "@teste.com";

        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "nome": "Usuario Teste",
                        "email": "%s",
                        "senha": "Senha123!"
                    }
                    """.formatted(email)))
                .andExpect(status().isCreated());

        String token = obterToken(email);

        String categoriaJson = mockMvc.perform(post("/categorias")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "nome": "Alimentação",
                        "descricao": "Categoria de teste"
                    }
                    """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long categoriaId = com.jayway.jsonpath.JsonPath
                .parse(categoriaJson).read("$.id", Long.class);

        String transacaoJson = mockMvc.perform(post("/transacoes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "descricao": "Compra de teste",
                        "valor": 100.00,
                        "tipo": "DESPESA",
                        "data": "2026-12-01",
                        "categoriaId": %d
                    }
                    """.formatted(categoriaId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long transacaoId = com.jayway.jsonpath.JsonPath
                .parse(transacaoJson).read("$.id", Long.class);

        mockMvc.perform(get("/transacoes/{id}", transacaoId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void deveBloquearListagemSemToken() throws Exception{

        mockMvc.perform(
                get("/transacoes")
        ).andExpect(status().isForbidden());
    }

    @Test
    void devePermitirListagemComTokenValido() throws Exception{

        mockMvc.perform(
                post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Carlos\",\"email\":\"carlos.jwt@email.com\",\"senha\":\"Senha123\"}")
        );

        MvcResult resultadoLogin = mockMvc.perform(
                post("/auth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Carlos\",\"email\":\"carlos.jwt@email.com\",\"senha\":\"Senha123\"}")

        ).andReturn();

        String resposta = resultadoLogin.getResponse().getContentAsString();
        String token = JsonPath.read(resposta, "$.token");

        mockMvc.perform(
                get("/transacoes")
                        .header("Authorization", "Bearer " + token)
        ).andExpect(status().isOk());
    }

    @Test
    void deveBloquearAcessoComTokenInvalido() throws Exception {

        mockMvc.perform(
                post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Carlos\",\"email\":\"carlos.jwt@email.com\",\"senha\":\"Senha123\"}")
        );

        mockMvc.perform(
                post("/auth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"carlos.jwt@email.com\",\"senha\":\"Senha123\"}")
        );

        String tokenInvalido = "token-invalido";

        mockMvc.perform(
                get("/transacoes")
                        .header("Authorization", "Bearer " + tokenInvalido)
        ).andExpect(status().isForbidden());
    }
}
