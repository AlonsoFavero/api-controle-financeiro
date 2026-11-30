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
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.UUID;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

@SpringBootTest
@AutoConfigureMockMvc
public class DespesaControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    WebApplicationContext webApplicationContext;

    @Autowired
    DespesaRepository despesaRepository;

    Long categoriaId;


    @BeforeEach
    void configurarCategoria() throws Exception {

        despesaRepository.deleteAll();

        String email = UUID.randomUUID() + "@teste.com";

        mockMvc.perform(
                post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "nome": "Usuario Teste",
                                "email": "%s",
                                "senha": "Senha123!"
                            }
                            """.formatted(email))
        ).andExpect(status().isCreated());

        String resposta = mockMvc.perform(
                        post("/auth")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "email": "%s",
                                "senha": "Senha123!"
                            }
                            """.formatted(email))
                ).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String token = JsonPath.read(resposta, "$.token");

        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .defaultRequest(get("/")
                        .header("Authorization", "Bearer " + token))
                .build();

        String categoriaResposta = mockMvc.perform(
                        post("/categorias")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"nome\":\"Alimentação\"}")
                ).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        categoriaId = ((Number) JsonPath.read(categoriaResposta, "$.id")).longValue();
    }


    @Test
    void deveListarDespesa() throws Exception {

        mockMvc.perform(
                get("/despesas")
        ).andExpect(status().isOk());
    }

    @Test
    void deveCadastrarDespesa() throws Exception {

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

    }

    @Test
    void deveRejeitarDespesaComCategoriaInexistente() throws Exception {

        mockMvc.perform(
                        post("/despesas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\":999}")

                ).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("não encontrado"))
                .andExpect(jsonPath("$.mensagem").value("categoria não encontrada"));

    }

    @Test
    void deveBuscarDespesaPorId() throws Exception {

        MvcResult resultado = mockMvc.perform(
                        post("/despesas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\":1}")

                ).andExpect(status().isCreated())
                .andReturn();

        String resposta = resultado.getResponse().getContentAsString();
        Number idNumero = JsonPath.read(resposta, "$.id");
        Long id = idNumero.longValue();

        mockMvc.perform(
                get("/despesas/{id}", id)
        ).andExpect(status().isOk());
    }

    @Test
    void deveAtualizarDespesa() throws Exception {

        MvcResult resultado = mockMvc.perform(
                        post("/despesas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\":1}")

                ).andExpect(status().isCreated())
                .andReturn();

        String resposta = resultado.getResponse().getContentAsString();
        Number idNumero = JsonPath.read(resposta, "$.id");
        Long id = idNumero.longValue();

        mockMvc.perform(
                put("/despesas/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia atualizada\", \"valor\":180.50, \"data\":\"2026-11-07\", \"categoriaId\":1}")
        ).andExpect(status().isOk());
    }

    @Test
    void deveExcluirDespesa() throws Exception {

        MvcResult resultado = mockMvc.perform(
                        post("/despesas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\":1}")

                ).andExpect(status().isCreated())
                .andReturn();

        String resposta = resultado.getResponse().getContentAsString();
        Number idNumero = JsonPath.read(resposta, "$.id");
        Long id = idNumero.longValue();

        mockMvc.perform(
                delete("/despesas/{id}", id)
        ).andExpect(status().isNoContent());
    }

    @Test
    void deveRejeitarDespesaSemDescricao() throws Exception {

        mockMvc.perform(
                        post("/despesas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\":1}")

                ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro de validação"))
                .andExpect(jsonPath("$.mensagem").value("must not be blank"));
    }

    @Test
    void deveRejeitarDespesaComValorNegativo() throws Exception {

        mockMvc.perform(
                        post("/despesas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"conta de energia\", \"valor\": -150.50, \"data\":\"2026-11-07\", \"categoriaId\":1}")

                ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro de validação"))
                .andExpect(jsonPath("$.mensagem").value("must be greater than 0"));
    }

    @Test
    void deveRejeitarDespesaSemData() throws Exception {

        mockMvc.perform(
                        post("/despesas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"conta de energia\", \"valor\":150.50, \"data\":null, \"categoriaId\":1}")

                ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro de validação"))
                .andExpect(jsonPath("$.mensagem").value("must not be null"));
        ;
    }

    @Test
    void deveRejeitarDespesaSemCategoria() throws Exception {

        mockMvc.perform(
                        post("/despesas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"conta de energia\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\":null}")

                ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro de validação"))
                .andExpect(jsonPath("$.mensagem").value("must not be null"));
        ;
    }

    @Test
    void deveRejeitarDespesaSemValor() throws Exception {
        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"conta de energia\", \"valor\":null, \"data\":\"2026-11-07\", \"categoriaId\":1}")

        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarDespesaComValorZero() throws Exception {

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"conta de energia\", \"valor\":0, \"data\":\"2026-11-07\", \"categoriaId\":1}")

        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarAtualizacaoComValorNegativo() throws Exception {

        MvcResult resultado = mockMvc.perform(
                        post("/despesas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\":1}")

                ).andExpect(status().isCreated())
                .andReturn();

        String resposta = resultado.getResponse().getContentAsString();
        Number idNumero = JsonPath.read(resposta, "$.id");
        Long id = idNumero.longValue();

        mockMvc.perform(
                        put("/despesas/{id}", id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"Conta de energia\", \"valor\":-100, \"data\":\"2026-11-07\", \"categoriaId\":1}")

                ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro de validação"))
                .andExpect(jsonPath("$.mensagem").value("must be greater than 0"));
        ;
    }

    @Test
    void deveRejeitarAtualizacaoSemDescricao() throws Exception {

        MvcResult resultado = mockMvc.perform(
                        post("/despesas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\":1}")

                ).andExpect(status().isCreated())
                .andReturn();

        String resposta = resultado.getResponse().getContentAsString();
        Number idNumero = JsonPath.read(resposta, "$.id");
        Long id = idNumero.longValue();

        mockMvc.perform(
                        put("/despesas/{id}", id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\":1}")

                ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro de validação"))
                .andExpect(jsonPath("$.mensagem").value("must not be blank"));
        ;
    }

    @Test
    void deveRejeitarAtualizacaoSemCategoria() throws Exception {

        MvcResult resultado = mockMvc.perform(
                        post("/despesas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\":1}")

                ).andExpect(status().isCreated())
                .andReturn();

        String resposta = resultado.getResponse().getContentAsString();
        Number idNumero = JsonPath.read(resposta, "$.id");
        Long id = idNumero.longValue();

        mockMvc.perform(
                        put("/despesas/{id}", id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\": null}")

                ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro de validação"))
                .andExpect(jsonPath("$.mensagem").value("must not be null"));
    }

    @Test
    void deveRejeitarAtualizacaoComCategoriaInexistente() throws Exception {

        MvcResult resultado = mockMvc.perform(
                        post("/despesas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\":1}")

                ).andExpect(status().isCreated())
                .andReturn();

        String resposta = resultado.getResponse().getContentAsString();
        Number idNumero = JsonPath.read(resposta, "$.id");
        Long id = idNumero.longValue();

        mockMvc.perform(
                        put("/despesas/{id}", id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\":999}")

                ).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("não encontrado"))
                .andExpect(jsonPath("$.mensagem").value("categoria não encontrada"));
    }

    @Test
    void deveRejeitarAtualizacaoSemData() throws Exception {

        MvcResult resultado = mockMvc.perform(
                        post("/despesas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\":1}")

                ).andExpect(status().isCreated())
                .andReturn();

        String resposta = resultado.getResponse().getContentAsString();
        Number idNumero = JsonPath.read(resposta, "$.id");
        Long id = idNumero.longValue();

        mockMvc.perform(
                        put("/despesas/{id}", id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\": null, \"categoriaId\":1}")

                ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro de validação"))
                .andExpect(jsonPath("$.mensagem").value("must not be null"));
        ;
    }

    @Test
    void deveRejeitarAtualizacaoSemValor() throws Exception {

        MvcResult resultado = mockMvc.perform(
                        post("/despesas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\":1}")

                ).andExpect(status().isCreated())
                .andReturn();

        String resposta = resultado.getResponse().getContentAsString();
        Number idNumero = JsonPath.read(resposta, "$.id");
        Long id = idNumero.longValue();

        mockMvc.perform(
                put("/despesas/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":null, \"data\":\"2026-11-07\", \"categoriaId\":1}")

        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarAtualizacaoComValorZero() throws Exception {

        MvcResult resultado = mockMvc.perform(
                        post("/despesas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\":1}")

                ).andExpect(status().isCreated())
                .andReturn();

        String resposta = resultado.getResponse().getContentAsString();
        Number idNumero = JsonPath.read(resposta, "$.id");
        Long id = idNumero.longValue();

        mockMvc.perform(
                put("/despesas/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":0, \"data\":\"2026-11-07\", \"categoriaId\":1}")

        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornar404QuandoDespesaNaoExistir() throws Exception {

        mockMvc.perform(
                        get("/despesas/999")
                ).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("não encontrado"))
                .andExpect(jsonPath("$.mensagem").value("Despesa não encontrada"));
    }

    @Test
    void deveListarDespesaPorCategoria() throws Exception {

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-07\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                        get("/despesas/categoria/1")
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].descricao").value("Conta de energia"))
                .andExpect(jsonPath("$", hasSize(1)));


        mockMvc.perform(
                post("/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Trasporte\"}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Passagem de Ônibus \", \"valor\":20.00, \"data\":\"2026-11-08\", \"categoriaId\":2}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                        get("/despesas/categoria/1")
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

    }

    @Test
    void deveRetornar404QuandoCategoriaNaoExiste() throws Exception {

        mockMvc.perform(
                        get("/despesas/categoria/999")
                ).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("não encontrado"))
                .andExpect(jsonPath("$.mensagem").value("categoria não encontrada"));
    }

    @Test
    void deveRetornarListaVaziaQuandoCategoriaNaoPossuiDespesa() throws Exception {

        mockMvc.perform(
                        get("/despesas/categoria/1")
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

    }

    @Test
    void deveBuscarDespesaPorPeriodo() throws Exception {

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-10\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                        get("/despesas/periodo")
                                .param("inicio", "2026-11-01")
                                .param("fim", "2026-11-30")
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremDespesasNoPeriodo() throws Exception {

        mockMvc.perform(
                        get("/despesas/periodo")
                                .param("inicio", "2026-11-01")
                                .param("fim", "2026-11-30")
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void deveRetornarErroQuandoDataInicialForPosteriorADataFinal() throws Exception {

        mockMvc.perform(
                get("/despesas/periodo")
                        .param("fim", "2026-11-01")
                        .param("inicio", "2026-11-30")
        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornarApenasDespesasDentroDoPeriodo() throws Exception {

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-10\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-12-10\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                        get("/despesas/periodo")
                                .param("inicio", "2026-11-01")
                                .param("fim", "2026-11-30")
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void deveIncluirDespesasNasDatasInicialEFinal() throws Exception {

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-01\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-30\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                        get("/despesas/periodo")
                                .param("inicio", "2026-11-01")
                                .param("fim", "2026-11-30")
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));
    }

    @Test
    void deveBuscarDespesasPorFaixaDeValor() throws Exception {

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":150.50, \"data\":\"2026-11-01\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":600.50, \"data\":\"2026-11-30\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                        get("/despesas/valor")
                                .param("valorMaximo", "500.00")
                                .param("valorMinimo", "100.00")
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void deveIncluirDespesasNosLimitesDaFaixaDeValor() throws Exception {

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":100.00, \"data\":\"2026-11-01\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":500.00, \"data\":\"2026-11-30\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                        get("/despesas/valor")
                                .param("valorMaximo", "500.00")
                                .param("valorMinimo", "100.00")
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremDespesasNaFaixaDeValor() throws Exception {

        mockMvc.perform(
                        get("/despesas/valor")
                                .param("valorMaximo", "500.00")
                                .param("valorMinimo", "100.00")
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void deveRetornarErroQuandoValorMinimoForMaiorQueMaximo() throws Exception {

        mockMvc.perform(
                get("/despesas/valor")
                        .param("valorMaximo", "100.00")
                        .param("valorMinimo", "500.00")
        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveBuscarDespesasPorCategoriaEFaixaDeValor() throws Exception {

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":150.00, \"data\":\"2026-11-30\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":600.00, \"data\":\"2026-11-30\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                        get("/despesas/categoria-valor")
                                .param("categoriaId", "1")
                                .param("valorMinimo", "100.00")
                                .param("valorMaximo", "500.00")

                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremDespesasPorCategoriaEFaixaDeValor() throws Exception {

        mockMvc.perform(
                        get("/despesas/categoria-valor")
                                .param("categoriaId", "1")
                                .param("valorMinimo", "100.00")
                                .param("valorMaximo", "500.00")

                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void deveRetornarErroQuandoValorMinimoForMaiorQueMaximoNoFiltroCombinado() throws Exception {

        mockMvc.perform(
                get("/despesas/categoria-valor")
                        .param("categoriaId", "1")
                        .param("valorMinimo", "500.00")
                        .param("valorMaximo", "100.00")

        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveBuscarDespesasPorCategoriaEPeriodo() throws Exception {

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":150.00, \"data\":\"2026-10-11\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":600.00, \"data\":\"2026-11-30\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                        get("/despesas/categoria-periodo")
                                .param("categoriaId", "1")
                                .param("dataInicial", "2026-10-01")
                                .param("dataFinal", "2026-10-31")

                ).andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));

    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremDespesasPorCategoriaEPeriodo() throws Exception {

        mockMvc.perform(
                        get("/despesas/categoria-periodo")
                                .param("categoriaId", "1")
                                .param("dataInicial", "2026-10-01")
                                .param("dataFinal", "2026-10-31")

                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void deveIncluirDatasLimiteNoFiltroPorCategoriaEPeriodo() throws Exception {

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":150.00, \"data\":\"2026-10-01\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":600.00, \"data\":\"2026-10-31\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                        get("/despesas/categoria-periodo")
                                .param("categoriaId", "1")
                                .param("dataInicial", "2026-10-01")
                                .param("dataFinal", "2026-10-31")

                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));
    }

    @Test
    void deveRetornarErroQuandoDataInicialForPosteriorADataFinalNoFiltroCombinado() throws Exception {

        mockMvc.perform(
                get("/despesas/categoria-periodo")
                        .param("categoriaId", "1")
                        .param("dataInicial", "2026-10-31")
                        .param("dataFinal", "2026-10-01")
        ).andExpect(status().isBadRequest());
    }

    @Test
    void devePaginarDespesasPorCategoriaEPeriodo() throws Exception {

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":150.00, \"data\":\"2026-10-31\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":600.00, \"data\":\"2026-10-31\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":150.00, \"data\":\"2026-10-31\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                        get("/despesas/categoria-periodo")
                                .param("categoriaId", "1")
                                .param("dataInicial", "2026-10-31")
                                .param("dataFinal", "2026-10-31")
                                .param("page", "0")
                                .param("size", "2")

                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements", is(3)));
    }

    @Test
    void deveRetornarSegundaPaginaNoFiltroPorCategoriaEPeriodo() throws Exception {

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":150.00, \"data\":\"2026-10-31\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":600.00, \"data\":\"2026-10-31\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":150.00, \"data\":\"2026-10-31\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                        get("/despesas/categoria-periodo")
                                .param("categoriaId", "1")
                                .param("dataInicial", "2026-10-31")
                                .param("dataFinal", "2026-10-31")
                                .param("page", "1")
                                .param("size", "2")

                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements", is(3)));
    }

    @Test
    void deveOrdenarDespesasPorValor() throws Exception {

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":300.00, \"data\":\"2026-10-31\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":600.00, \"data\":\"2026-10-31\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":150.00, \"data\":\"2026-10-31\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                        get("/despesas")
                                .param("sort", "valor,asc")
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].valor", is(150.0)))
                .andExpect(jsonPath("$.content[1].valor", is(300.0)))
                .andExpect(jsonPath("$.content[2].valor", is(600.0)));

    }

    @Test
    void deveOrdenarDespesasPorData() throws Exception {

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":300.00, \"data\":\"2026-10-11\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":600.00, \"data\":\"2026-11-15\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\":\"Conta de energia\", \"valor\":150.00, \"data\":\"2026-10-05\", \"categoriaId\":1}")

        ).andExpect(status().isCreated());

        mockMvc.perform(
                        get("/despesas")
                                .param("sort", "data,desc")
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].data", is("2026-11-15")))
                .andExpect(jsonPath("$.content[1].data", is("2026-10-11")))
                .andExpect(jsonPath("$.content[2].data", is("2026-10-05")));
    }
}
