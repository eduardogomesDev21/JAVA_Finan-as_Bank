package com.financeflow.backend.repository;

import com.financeflow.backend.entity.Despesa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DespesaRepository extends JpaRepository<Despesa, Long>, JpaSpecificationExecutor<Despesa> {

    boolean existsByCategoriaId(Long categoriaId);

    Page<Despesa> findAllByUsuarioId(Long userId, Pageable pageable);

    Optional<Despesa> findByIdAndUsuarioId(Long id, Long userId);

    @Query("SELECT SUM(d.valor) FROM Despesa d WHERE d.usuario.id = :userId AND d.data BETWEEN :start AND :end")
    BigDecimal sumTotalByUsuarioIdAndPeriod(@Param("userId") Long userId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT d.categoria.nome, SUM(d.valor) FROM Despesa d WHERE d.usuario.id = :userId AND d.data BETWEEN :start AND :end GROUP BY d.categoria.nome")
    List<Object[]> sumGroupedByCategoriaForPeriod(@Param("userId") Long userId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT d.data, SUM(d.valor) FROM Despesa d WHERE d.usuario.id = :userId AND d.data BETWEEN :start AND :end GROUP BY d.data ORDER BY d.data")
    List<Object[]> sumGroupedByDateForPeriod(@Param("userId") Long userId, @Param("start") LocalDate start, @Param("end") LocalDate end);
}
