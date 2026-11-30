package com.example.apicontrolefinanceiro.repository;

import com.example.apicontrolefinanceiro.model.TipoTransacao;
import com.example.apicontrolefinanceiro.model.Transacao;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransacaoRepository extends JpaRepository<Transacao,Long> {

    Page<Transacao> findByUsuarioId(Long usuarioId, Pageable pageable);
    List<Transacao> findByTipo(TipoTransacao tipo);
    List<Transacao> findByDataBetween(LocalDate inicio, LocalDate fim);
    List<Transacao> findAllByOrderByDataDesc();
    List<Transacao> findAllByValorBetween(BigDecimal valorMinimo, BigDecimal valorMaximo);
    Optional<Transacao> findByIdAndUsuarioId(Long id, Long usuarioId);
    List<Transacao> findByUsuarioId(Long usuarioId);
    List<Transacao> findByTipoAndUsuarioId(TipoTransacao tipo, Long usuarioId);
    List<Transacao> findByDataBetweenAndUsuarioId(LocalDate inicio, LocalDate fim, Long usuarioId);
    List<Transacao> findByUsuarioIdOrderByDataDesc(Long usuarioId);
    List<Transacao> findByValorBetweenAndUsuarioId(BigDecimal minimo, BigDecimal maximo, Long usuarioId);
}
