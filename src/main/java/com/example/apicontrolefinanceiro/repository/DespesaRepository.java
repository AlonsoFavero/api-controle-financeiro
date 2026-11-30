package com.example.apicontrolefinanceiro.repository;

import com.example.apicontrolefinanceiro.model.Despesa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DespesaRepository extends JpaRepository<Despesa, Long> {

    List<Despesa> findByCategoriaIdAndUsuarioId(Long categoriaId, Long usuarioId);
    Page<Despesa> findByDataBetweenAndUsuarioId(LocalDate inicio, LocalDate fim, Long usuarioId, Pageable pageable);
    Page<Despesa> findByValorBetweenAndUsuarioId(BigDecimal valorMinimo, BigDecimal valorMaximo, Long usuarioId, Pageable pageable);
    Page<Despesa> findByCategoriaIdAndValorBetweenAndUsuarioId(Long categoriaId, BigDecimal valorMinimo, BigDecimal valorMaximo, Long usuarioId, Pageable pageable);
    Page<Despesa> findByCategoriaIdAndDataBetweenAndUsuarioId(Long categoriaId, LocalDate dataInicial, LocalDate dataFinal, Long usuarioId, Pageable pageable);
    Page<Despesa> findByUsuarioId(Long usuarioId, Pageable pageable);
    Optional<Despesa> findByIdAndUsuarioId(Long id, Long usuarioId);
    List<Despesa> findByCategoriaId(Long categoriaId);

    @Query("SELECT COALESCE(SUM(d.valor), 0) FROM Despesa d WHERE d.data BETWEEN :inicio AND :fim AND d.usuario.id = :usuarioId")
    BigDecimal somarDespesasPorPeriodo(
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim,
            @Param("usuarioId") Long usuarioId
    );
}
