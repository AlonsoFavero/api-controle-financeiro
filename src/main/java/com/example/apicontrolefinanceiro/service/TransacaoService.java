
package com.example.apicontrolefinanceiro.service;

import com.example.apicontrolefinanceiro.dto.ResumoFinanceiroDTO;
import com.example.apicontrolefinanceiro.dto.TransacaoRequestDTO;
import com.example.apicontrolefinanceiro.dto.TransacaoResponseDTO;
import com.example.apicontrolefinanceiro.model.Categoria;
import com.example.apicontrolefinanceiro.model.TipoTransacao;
import com.example.apicontrolefinanceiro.model.Transacao;
import com.example.apicontrolefinanceiro.model.Usuario;
import com.example.apicontrolefinanceiro.repository.CategoriaRepository;
import com.example.apicontrolefinanceiro.repository.TransacaoRepository;
import com.example.apicontrolefinanceiro.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public TransacaoService(
            TransacaoRepository transacaoRepository,
            CategoriaRepository categoriaRepository,
            UsuarioRepository usuarioRepository) {
        this.transacaoRepository = transacaoRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public TransacaoResponseDTO salvar(TransacaoRequestDTO dados) {
        Transacao transacao = new Transacao();

        transacao.setDescricao(dados.getDescricao());
        transacao.setValor(dados.getValor());
        transacao.setTipo(dados.getTipo());
        transacao.setData(dados.getData());
        transacao.setCategoria(buscarCategoriaPorId(dados.getCategoriaId()));
        transacao.setUsuario(buscarUsuarioAutenticado());

        return converterParaDTO(transacaoRepository.save(transacao));
    }

    public List<TransacaoResponseDTO> listar() {
        return transacaoRepository.findByUsuarioId(
                        buscarUsuarioAutenticado().getId())
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    public TransacaoResponseDTO buscarPorId(Long id) {
        return converterParaDTO(buscarEntidadePorId(id));
    }

    public void excluirPorId(Long id) {
        Transacao transacao = buscarEntidadePorId(id);
        transacaoRepository.delete(transacao);
    }

    public TransacaoResponseDTO atualizar(
            Long id, TransacaoRequestDTO novosDados) {

        Transacao transacao = buscarEntidadePorId(id);

        transacao.setDescricao(novosDados.getDescricao());
        transacao.setData(novosDados.getData());
        transacao.setTipo(novosDados.getTipo());
        transacao.setValor(novosDados.getValor());
        transacao.setCategoria(
                buscarCategoriaPorId(novosDados.getCategoriaId()));

        return converterParaDTO(transacaoRepository.save(transacao));
    }

    public BigDecimal calcularSaldo() {
        BigDecimal saldo = BigDecimal.ZERO;

        for (Transacao transacao : buscarTransacoesDoUsuario()) {
            if (transacao.getTipo() == TipoTransacao.RECEITA) {
                saldo = saldo.add(transacao.getValor());
            } else {
                saldo = saldo.subtract(transacao.getValor());
            }
        }

        return saldo;
    }

    public List<TransacaoResponseDTO> buscarPorTipo(TipoTransacao tipo) {
        return transacaoRepository.findByTipoAndUsuarioId(
                        tipo, buscarUsuarioAutenticado().getId())
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    public BigDecimal calcularTotalReceitas() {
        BigDecimal total = BigDecimal.ZERO;

        for (Transacao transacao : buscarTransacoesDoUsuario()) {
            if (transacao.getTipo() == TipoTransacao.RECEITA) {
                total = total.add(transacao.getValor());
            }
        }

        return total;
    }

    public BigDecimal calcularTotalDespesas() {
        BigDecimal total = BigDecimal.ZERO;

        for (Transacao transacao : buscarTransacoesDoUsuario()) {
            if (transacao.getTipo() == TipoTransacao.DESPESA) {
                total = total.add(transacao.getValor());
            }
        }

        return total;
    }

    public List<TransacaoResponseDTO> buscarPorPeriodo(
            LocalDate inicio, LocalDate fim) {

        validarPeriodo(inicio, fim);

        return transacaoRepository.findByDataBetweenAndUsuarioId(
                        inicio, fim, buscarUsuarioAutenticado().getId())
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    public BigDecimal calcularReceitasPorPeriodo(
            LocalDate inicio, LocalDate fim) {

        validarPeriodo(inicio, fim);

        BigDecimal total = BigDecimal.ZERO;

        for (Transacao transacao : buscarTransacoesPorPeriodo(inicio, fim)) {
            if (transacao.getTipo() == TipoTransacao.RECEITA) {
                total = total.add(transacao.getValor());
            }
        }

        return total;
    }

    public BigDecimal calcularDespesasPorPeriodo(
            LocalDate inicio, LocalDate fim) {

        validarPeriodo(inicio, fim);

        BigDecimal total = BigDecimal.ZERO;

        for (Transacao transacao : buscarTransacoesPorPeriodo(inicio, fim)) {
            if (transacao.getTipo() == TipoTransacao.DESPESA) {
                total = total.add(transacao.getValor());
            }
        }

        return total;
    }

    public BigDecimal calcularSaldoPorPeriodo(
            LocalDate inicio, LocalDate fim) {

        BigDecimal receitas = calcularReceitasPorPeriodo(inicio, fim);
        BigDecimal despesas = calcularDespesasPorPeriodo(inicio, fim);

        return receitas.subtract(despesas);
    }

    public ResumoFinanceiroDTO calcularResumoPorPeriodo(
            LocalDate inicio, LocalDate fim) {

        BigDecimal receitas = calcularReceitasPorPeriodo(inicio, fim);
        BigDecimal despesas = calcularDespesasPorPeriodo(inicio, fim);
        BigDecimal saldo = receitas.subtract(despesas);

        return new ResumoFinanceiroDTO(receitas, despesas, saldo);
    }

    public List<TransacaoResponseDTO> listarPorDataDesc() {
        return transacaoRepository.findByUsuarioIdOrderByDataDesc(
                        buscarUsuarioAutenticado().getId())
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    public List<TransacaoResponseDTO> buscarPorFaixaDeValor(
            BigDecimal valorMinimo, BigDecimal valorMaximo) {

        if (valorMinimo.compareTo(valorMaximo) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Faixa de valores inválida");
        }

        return transacaoRepository.findByValorBetweenAndUsuarioId(
                        valorMinimo, valorMaximo,
                        buscarUsuarioAutenticado().getId())
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    public Page<TransacaoResponseDTO> listarPaginado(Pageable pageable) {
        return transacaoRepository.findByUsuarioId(
                        buscarUsuarioAutenticado().getId(), pageable)
                .map(this::converterParaDTO);
    }

    public Categoria buscarCategoriaPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Categoria não encontrada"));
    }

    private Transacao buscarEntidadePorId(Long id) {
        return transacaoRepository.findByIdAndUsuarioId(
                        id, buscarUsuarioAutenticado().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Transação não encontrada"));
    }

    private Usuario buscarUsuarioAutenticado() {
        var autenticacao = SecurityContextHolder.getContext().getAuthentication();

        if (autenticacao == null || !autenticacao.isAuthenticated()
                || autenticacao.getName() == null
                || autenticacao.getName().equals("anonymousUser")) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Usuário não autenticado");
        }

        return usuarioRepository.findByEmail(autenticacao.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));
    }

    private List<Transacao> buscarTransacoesDoUsuario() {
        return transacaoRepository.findByUsuarioId(
                buscarUsuarioAutenticado().getId());
    }

    private List<Transacao> buscarTransacoesPorPeriodo(
            LocalDate inicio, LocalDate fim) {

        return transacaoRepository.findByDataBetweenAndUsuarioId(
                inicio, fim, buscarUsuarioAutenticado().getId());
    }

    private void validarPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio.isAfter(fim)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Período inválido");
        }
    }

    private TransacaoResponseDTO converterParaDTO(Transacao transacao) {
        return new TransacaoResponseDTO(transacao);
    }
}
