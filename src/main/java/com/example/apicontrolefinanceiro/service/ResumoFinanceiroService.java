package com.example.apicontrolefinanceiro.service;

import com.example.apicontrolefinanceiro.model.ResumoFinanceiro;
import com.example.apicontrolefinanceiro.repository.DespesaRepository;
import com.example.apicontrolefinanceiro.repository.ReceitaRepository;
import com.example.apicontrolefinanceiro.repository.UsuarioRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class ResumoFinanceiroService {

    private final ReceitaRepository receitaRepository;
    private final DespesaRepository despesaRepository;
    private final UsuarioRepository usuarioRepository;

    public ResumoFinanceiroService(ReceitaRepository receitaRepository, DespesaRepository despesaRepository, UsuarioRepository usuarioRepository) {
        this.receitaRepository = receitaRepository;
        this.despesaRepository = despesaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public ResumoFinanceiro gerarResumo(LocalDate inicio, LocalDate fim){

        Long usuarioId = usuarioRepository.findByEmail(
                SecurityContextHolder.getContext().getAuthentication().getName()
        ).orElseThrow().getId();

      BigDecimal totalReceitas = receitaRepository.somarReceitasPorPeriodo(inicio, fim, usuarioId);

       BigDecimal totalDespesas = despesaRepository.somarDespesasPorPeriodo(inicio, fim, usuarioId);
        BigDecimal saldo = totalReceitas.subtract(totalDespesas);

        return new ResumoFinanceiro(totalReceitas, totalDespesas, saldo);
    }
}
