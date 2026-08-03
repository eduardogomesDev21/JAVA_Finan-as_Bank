package com.financeflow.backend.repository;

import com.financeflow.backend.entity.Receita;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReceitaSpecification {

    public static Specification<Receita> hasUsuarioId(Long userId) {
        return (root, query, cb) -> cb.equal(root.get("usuario").get("id"), userId);
    }

    public static Specification<Receita> hasDescricao(String search) {
        return (root, query, cb) -> {
            if (search == null || search.trim().isEmpty()) return null;
            return cb.like(cb.lower(root.get("descricao")), "%" + search.toLowerCase() + "%");
        };
    };

    public static Specification<Receita> hasCategoriaId(Long categoriaId) {
        return (root, query, cb) -> {
            if (categoriaId == null) return null;
            return cb.equal(root.get("categoria").get("id"), categoriaId);
        };
    }

    public static Specification<Receita> hasValorMin(BigDecimal min) {
        return (root, query, cb) -> {
            if (min == null) return null;
            return cb.greaterThanOrEqualTo(root.get("valor"), min);
        };
    }

    public static Specification<Receita> hasValorMax(BigDecimal max) {
        return (root, query, cb) -> {
            if (max == null) return null;
            return cb.lessThanOrEqualTo(root.get("valor"), max);
        };
    }

    public static Specification<Receita> hasDataBetween(LocalDate start, LocalDate end) {
        return (root, query, cb) -> {
            if (start == null && end == null) return null;
            if (start != null && end == null) return cb.greaterThanOrEqualTo(root.get("data"), start);
            if (start == null && end != null) return cb.lessThanOrEqualTo(root.get("data"), end);
            return cb.between(root.get("data"), start, end);
        };
    }
}
