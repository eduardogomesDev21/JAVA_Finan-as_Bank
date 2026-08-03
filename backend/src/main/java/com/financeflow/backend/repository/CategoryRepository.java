package com.financeflow.backend.repository;

import com.financeflow.backend.entity.Category;
import com.financeflow.backend.entity.CategoryTipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    @Query("SELECT c FROM Category c WHERE c.user IS NULL OR c.user.id = :userId")
    List<Category> findAllVisibleToUser(@Param("userId") Long userId);

    @Query("SELECT c FROM Category c WHERE (c.user IS NULL OR c.user.id = :userId) AND c.tipo = :tipo")
    List<Category> findAllVisibleToUserAndTipo(@Param("userId") Long userId, @Param("tipo") CategoryTipo tipo);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Category c " +
           "WHERE LOWER(c.nome) = LOWER(:nome) AND c.tipo = :tipo AND (c.user IS NULL OR c.user.id = :userId)")
    boolean existsByNomeAndTipoAndUserOrSystem(@Param("nome") String nome, @Param("tipo") CategoryTipo tipo, @Param("userId") Long userId);

    Optional<Category> findByIdAndUserId(Long id, Long userId);
}
