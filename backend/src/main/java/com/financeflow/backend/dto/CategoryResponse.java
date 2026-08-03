package com.financeflow.backend.dto;

import com.financeflow.backend.entity.CategoryTipo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryResponse {
    private Long id;
    private String nome;
    private CategoryTipo tipo;
    private Long userId;
}
