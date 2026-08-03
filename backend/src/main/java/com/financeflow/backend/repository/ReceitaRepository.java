package com.financeflow.backend.repository;

import com.financeflow.backend.entity.Receita;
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
public interface ReceitaRepository extends JpaRepository<Receita, Long>, JpaSpecificationExecutor<Receita> {

    boolean existsByCategoriaId(Long categoriaId);

    Page<Receita> findAllByUsuarioId(Long userId, Pageable pageable);

    Optional<Receita> findByIdAndUsuarioId(Long id, Long userId);

    @Query("SELECT SUM(r.valor) FROM Receita r WHERE r.usuario.id = :userId AND r.data BETWEEN :start AND :end")
    BigDecimal sumTotalByUsuarioIdAndPeriod(@Param("userId") Long userId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT r.categoria.nome, SUM(r.valor) FROM Receita r WHERE r.usuario.id = :userId AND r.data BETWEEN :start AND :end GROUP BY r.categoria.nome")
    List<Object[]> sumGroupedByCategoriaForPeriod(@Param("userId") Long userId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT r.data, SUM(r.valor) FROM Receita r WHERE r.usuario.id = :userId AND r.data BETWEEN :start AND :end GROUP BY r.data ORDER BY r.data")
    List<Object[]> sumGroupedByDateForPeriod(@Param("userId") Long userId, @Param("start") LocalDate start, @Param("end") LocalDate end);
}
