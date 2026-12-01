
package com.example.apicontrolefinanceiro.controller;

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

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DespesaControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    WebApplicationContext webApplicationContext;

    private Long categoriaId;

    @BeforeEach
    void configurarCategoria() throws Exception {

        String email = UUID.randomUUID() + "@teste.com";
        String senha = "Senha123!";

        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "nome": "Usuario Teste",
                            "email": "%s",
                            "senha": "%s"
                        }
                        """.formatted(email, senha)))
                .andExpect(status().isCreated());

        String respostaLogin = mockMvc.perform(post("/auth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "email": "%s",
                            "senha": "%s"
                        }
                        """.formatted(email, senha)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String token = JsonPath.read(respostaLogin, "$.token");

        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .defaultRequest(get("/")
                        .header("Authorization", "Bearer " + token))
                .build();

        categoriaId = criarCategoria("Alimentação");
    }

    private Long criarCategoria(String nome) throws Exception {

        String resposta = mockMvc.perform(post("/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"nome":"%s"}
                        """.formatted(nome)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return ((Number) JsonPath.read(resposta, "$.id")).longValue();
    }

    private String jsonDespesa(
            String descricao,
            String valor,
            String data,
            String idCategoria) {

        String dataJson = data == null ? "null" : "\"" + data + "\"";

        return """
                {
                    "descricao": "%s",
                    "valor": %s,
                    "data": %s,
                    "categoriaId": %s
                }
                """.formatted(descricao, valor, dataJson, idCategoria);
    }

    private MvcResult criarDespesa(
            String descricao,
            String valor,
            String data,
            Long idCategoria) throws Exception {

        return mockMvc.perform(post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDespesa(
                                descricao,
                                valor,
                                data,
                                String.valueOf(idCategoria))))
                .andExpect(status().isCreated())
                .andReturn();
    }

    private Long obterIdDespesa(MvcResult resultado) throws Exception {
        return ((Number) JsonPath.read(
                resultado.getResponse().getContentAsString(),
                "$.id")).longValue();
    }

    @Test
    void deveListarDespesa() throws Exception {
        mockMvc.perform(get("/despesas"))
                .andExpect(status().isOk());
    }

    @Test
    void deveCadastrarDespesa() throws Exception {
        criarDespesa("Conta de energia", "150.50", "2026-11-07", categoriaId);
    }

    @Test
    void deveRejeitarDespesaComCategoriaInexistente() throws Exception {
        mockMvc.perform(post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDespesa(
                                "Conta de energia", "150.50", "2026-11-07", "999")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("não encontrado"))
                .andExpect(jsonPath("$.mensagem").value("categoria não encontrada"));
    }

    @Test
    void deveBuscarDespesaPorId() throws Exception {
        Long id = obterIdDespesa(criarDespesa(
                "Conta de energia", "150.50", "2026-11-07", categoriaId));

        mockMvc.perform(get("/despesas/{id}", id))
                .andExpect(status().isOk());
    }

    @Test
    void deveAtualizarDespesa() throws Exception {
        Long id = obterIdDespesa(criarDespesa(
                "Conta de energia", "150.50", "2026-11-07", categoriaId));

        mockMvc.perform(put("/despesas/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDespesa(
                                "Conta de energia atualizada",
                                "180.50",
                                "2026-11-07",
                                String.valueOf(categoriaId))))
                .andExpect(status().isOk());
    }

    @Test
    void deveExcluirDespesa() throws Exception {
        Long id = obterIdDespesa(criarDespesa(
                "Conta de energia", "150.50", "2026-11-07", categoriaId));

        mockMvc.perform(delete("/despesas/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRejeitarDespesaSemDescricao() throws Exception {
        mockMvc.perform(post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDespesa("", "150.50", "2026-11-07",
                                String.valueOf(categoriaId))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro de validação"))
                .andExpect(jsonPath("$.mensagem").value("must not be blank"));
    }

    @Test
    void deveRejeitarDespesaComValorNegativo() throws Exception {
        mockMvc.perform(post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDespesa("Conta", "-150.50", "2026-11-07",
                                String.valueOf(categoriaId))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("must be greater than 0"));
    }

    @Test
    void deveRejeitarDespesaSemData() throws Exception {
        mockMvc.perform(post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDespesa("Conta", "150.50", null,
                                String.valueOf(categoriaId))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("must not be null"));
    }

    @Test
    void deveRejeitarDespesaSemCategoria() throws Exception {
        mockMvc.perform(post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDespesa("Conta", "150.50", "2026-11-07", "null")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("must not be null"));
    }

    @Test
    void deveRejeitarDespesaSemValor() throws Exception {
        mockMvc.perform(post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDespesa("Conta", "null", "2026-11-07",
                                String.valueOf(categoriaId))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarDespesaComValorZero() throws Exception {
        mockMvc.perform(post("/despesas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDespesa("Conta", "0", "2026-11-07",
                                String.valueOf(categoriaId))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarAtualizacaoComValorNegativo() throws Exception {
        Long id = obterIdDespesa(criarDespesa(
                "Conta", "150.50", "2026-11-07", categoriaId));

        mockMvc.perform(put("/despesas/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDespesa("Conta", "-100", "2026-11-07",
                                String.valueOf(categoriaId))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("must be greater than 0"));
    }

    @Test
    void deveRejeitarAtualizacaoSemDescricao() throws Exception {
        Long id = obterIdDespesa(criarDespesa(
                "Conta", "150.50", "2026-11-07", categoriaId));

        mockMvc.perform(put("/despesas/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDespesa("", "150.50", "2026-11-07",
                                String.valueOf(categoriaId))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("must not be blank"));
    }

    @Test
    void deveRejeitarAtualizacaoSemCategoria() throws Exception {
        Long id = obterIdDespesa(criarDespesa(
                "Conta", "150.50", "2026-11-07", categoriaId));

        mockMvc.perform(put("/despesas/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDespesa("Conta", "150.50", "2026-11-07", "null")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("must not be null"));
    }

    @Test
    void deveRejeitarAtualizacaoComCategoriaInexistente() throws Exception {
        Long id = obterIdDespesa(criarDespesa(
                "Conta", "150.50", "2026-11-07", categoriaId));

        mockMvc.perform(put("/despesas/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDespesa("Conta", "150.50", "2026-11-07", "999")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("categoria não encontrada"));
    }

    @Test
    void deveRejeitarAtualizacaoSemData() throws Exception {
        Long id = obterIdDespesa(criarDespesa(
                "Conta", "150.50", "2026-11-07", categoriaId));

        mockMvc.perform(put("/despesas/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDespesa("Conta", "150.50", null,
                                String.valueOf(categoriaId))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("must not be null"));
    }

    @Test
    void deveRejeitarAtualizacaoSemValor() throws Exception {
        Long id = obterIdDespesa(criarDespesa(
                "Conta", "150.50", "2026-11-07", categoriaId));

        mockMvc.perform(put("/despesas/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDespesa("Conta", "null", "2026-11-07",
                                String.valueOf(categoriaId))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarAtualizacaoComValorZero() throws Exception {
        Long id = obterIdDespesa(criarDespesa(
                "Conta", "150.50", "2026-11-07", categoriaId));

        mockMvc.perform(put("/despesas/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDespesa("Conta", "0", "2026-11-07",
                                String.valueOf(categoriaId))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornar404QuandoDespesaNaoExistir() throws Exception {
        mockMvc.perform(get("/despesas/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("não encontrado"))
                .andExpect(jsonPath("$.mensagem").value("Despesa não encontrada"));
    }

    @Test
    void deveListarDespesaPorCategoria() throws Exception {
        criarDespesa("Conta de energia", "150.50", "2026-11-07", categoriaId);

        mockMvc.perform(get("/despesas/categoria/{id}", categoriaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].descricao").value("Conta de energia"))
                .andExpect(jsonPath("$", hasSize(1)));

        Long segundaCategoriaId = criarCategoria("Transporte");

        criarDespesa("Passagem de Ônibus", "20.00", "2026-11-08",
                segundaCategoriaId);

        mockMvc.perform(get("/despesas/categoria/{id}", categoriaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void deveRetornar404QuandoCategoriaNaoExiste() throws Exception {
        mockMvc.perform(get("/despesas/categoria/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("não encontrado"))
                .andExpect(jsonPath("$.mensagem").value("categoria não encontrada"));
    }

    @Test
    void deveRetornarListaVaziaQuandoCategoriaNaoPossuiDespesa() throws Exception {
        mockMvc.perform(get("/despesas/categoria/{id}", categoriaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void deveBuscarDespesaPorPeriodo() throws Exception {
        criarDespesa("Conta", "150.50", "2026-11-10", categoriaId);

        mockMvc.perform(get("/despesas/periodo")
                        .param("inicio", "2026-11-01")
                        .param("fim", "2026-11-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremDespesasNoPeriodo() throws Exception {
        mockMvc.perform(get("/despesas/periodo")
                        .param("inicio", "2026-11-01")
                        .param("fim", "2026-11-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void deveRetornarErroQuandoDataInicialForPosteriorADataFinal() throws Exception {
        mockMvc.perform(get("/despesas/periodo")
                        .param("fim", "2026-11-01")
                        .param("inicio", "2026-11-30"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornarApenasDespesasDentroDoPeriodo() throws Exception {
        criarDespesa("Conta", "150.50", "2026-11-10", categoriaId);
        criarDespesa("Conta", "150.50", "2026-12-10", categoriaId);

        mockMvc.perform(get("/despesas/periodo")
                        .param("inicio", "2026-11-01")
                        .param("fim", "2026-11-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void deveIncluirDespesasNasDatasInicialEFinal() throws Exception {
        criarDespesa("Conta", "150.50", "2026-11-01", categoriaId);
        criarDespesa("Conta", "150.50", "2026-11-30", categoriaId);

        mockMvc.perform(get("/despesas/periodo")
                        .param("inicio", "2026-11-01")
                        .param("fim", "2026-11-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));
    }

    @Test
    void deveBuscarDespesasPorFaixaDeValor() throws Exception {
        criarDespesa("Conta", "150.50", "2026-11-01", categoriaId);
        criarDespesa("Conta", "600.50", "2026-11-30", categoriaId);

        mockMvc.perform(get("/despesas/valor")
                        .param("valorMaximo", "500.00")
                        .param("valorMinimo", "100.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void deveIncluirDespesasNosLimitesDaFaixaDeValor() throws Exception {
        criarDespesa("Conta", "100.00", "2026-11-01", categoriaId);
        criarDespesa("Conta", "500.00", "2026-11-30", categoriaId);

        mockMvc.perform(get("/despesas/valor")
                        .param("valorMaximo", "500.00")
                        .param("valorMinimo", "100.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremDespesasNaFaixaDeValor() throws Exception {
        mockMvc.perform(get("/despesas/valor")
                        .param("valorMaximo", "500.00")
                        .param("valorMinimo", "100.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void deveRetornarErroQuandoValorMinimoForMaiorQueMaximo() throws Exception {
        mockMvc.perform(get("/despesas/valor")
                        .param("valorMaximo", "100.00")
                        .param("valorMinimo", "500.00"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveBuscarDespesasPorCategoriaEFaixaDeValor() throws Exception {
        criarDespesa("Conta", "150.00", "2026-11-30", categoriaId);
        criarDespesa("Conta", "600.00", "2026-11-30", categoriaId);

        mockMvc.perform(get("/despesas/categoria-valor")
                        .param("categoriaId", String.valueOf(categoriaId))
                        .param("valorMinimo", "100.00")
                        .param("valorMaximo", "500.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremDespesasPorCategoriaEFaixaDeValor() throws Exception {
        mockMvc.perform(get("/despesas/categoria-valor")
                        .param("categoriaId", String.valueOf(categoriaId))
                        .param("valorMinimo", "100.00")
                        .param("valorMaximo", "500.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void deveRetornarErroQuandoValorMinimoForMaiorQueMaximoNoFiltroCombinado() throws Exception {
        mockMvc.perform(get("/despesas/categoria-valor")
                        .param("categoriaId", String.valueOf(categoriaId))
                        .param("valorMinimo", "500.00")
                        .param("valorMaximo", "100.00"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveBuscarDespesasPorCategoriaEPeriodo() throws Exception {
        criarDespesa("Conta", "150.00", "2026-10-11", categoriaId);
        criarDespesa("Conta", "600.00", "2026-11-30", categoriaId);

        mockMvc.perform(get("/despesas/categoria-periodo")
                        .param("categoriaId", String.valueOf(categoriaId))
                        .param("dataInicial", "2026-10-01")
                        .param("dataFinal", "2026-10-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremDespesasPorCategoriaEPeriodo() throws Exception {
        mockMvc.perform(get("/despesas/categoria-periodo")
                        .param("categoriaId", String.valueOf(categoriaId))
                        .param("dataInicial", "2026-10-01")
                        .param("dataFinal", "2026-10-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void deveIncluirDatasLimiteNoFiltroPorCategoriaEPeriodo() throws Exception {
        criarDespesa("Conta", "150.00", "2026-10-01", categoriaId);
        criarDespesa("Conta", "600.00", "2026-10-31", categoriaId);

        mockMvc.perform(get("/despesas/categoria-periodo")
                        .param("categoriaId", String.valueOf(categoriaId))
                        .param("dataInicial", "2026-10-01")
                        .param("dataFinal", "2026-10-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));
    }

    @Test
    void deveRetornarErroQuandoDataInicialForPosteriorADataFinalNoFiltroCombinado() throws Exception {
        mockMvc.perform(get("/despesas/categoria-periodo")
                        .param("categoriaId", String.valueOf(categoriaId))
                        .param("dataInicial", "2026-10-31")
                        .param("dataFinal", "2026-10-01"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void devePaginarDespesasPorCategoriaEPeriodo() throws Exception {
        criarDespesa("Conta", "150.00", "2026-10-31", categoriaId);
        criarDespesa("Conta", "600.00", "2026-10-31", categoriaId);
        criarDespesa("Conta", "150.00", "2026-10-31", categoriaId);

        mockMvc.perform(get("/despesas/categoria-periodo")
                        .param("categoriaId", String.valueOf(categoriaId))
                        .param("dataInicial", "2026-10-31")
                        .param("dataFinal", "2026-10-31")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements", is(3)));
    }

    @Test
    void deveRetornarSegundaPaginaNoFiltroPorCategoriaEPeriodo() throws Exception {
        criarDespesa("Conta", "150.00", "2026-10-31", categoriaId);
        criarDespesa("Conta", "600.00", "2026-10-31", categoriaId);
        criarDespesa("Conta", "150.00", "2026-10-31", categoriaId);

        mockMvc.perform(get("/despesas/categoria-periodo")
                        .param("categoriaId", String.valueOf(categoriaId))
                        .param("dataInicial", "2026-10-31")
                        .param("dataFinal", "2026-10-31")
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements", is(3)));
    }

    @Test
    void deveOrdenarDespesasPorValor() throws Exception {
        criarDespesa("Conta", "300.00", "2026-10-31", categoriaId);
        criarDespesa("Conta", "600.00", "2026-10-31", categoriaId);
        criarDespesa("Conta", "150.00", "2026-10-31", categoriaId);

        mockMvc.perform(get("/despesas").param("sort", "valor,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].valor", is(150.0)))
                .andExpect(jsonPath("$.content[1].valor", is(300.0)))
                .andExpect(jsonPath("$.content[2].valor", is(600.0)));
    }

    @Test
    void deveOrdenarDespesasPorData() throws Exception {
        criarDespesa("Conta", "300.00", "2026-10-11", categoriaId);
        criarDespesa("Conta", "600.00", "2026-11-15", categoriaId);
        criarDespesa("Conta", "150.00", "2026-10-05", categoriaId);

        mockMvc.perform(get("/despesas").param("sort", "data,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].data", is("2026-11-15")))
                .andExpect(jsonPath("$.content[1].data", is("2026-10-11")))
                .andExpect(jsonPath("$.content[2].data", is("2026-10-05")));
    }
}
