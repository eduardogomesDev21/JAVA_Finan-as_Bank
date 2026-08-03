package com.financeflow.backend.mapper;

import com.financeflow.backend.dto.ReceitaResponse;
import com.financeflow.backend.entity.Receita;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReceitaMapper {
    ReceitaMapper INSTANCE = Mappers.getMapper(ReceitaMapper.class);

    @Mapping(source = "categoria.id", target = "categoriaId")
    @Mapping(source = "categoria.nome", target = "categoriaNome")
    @Mapping(source = "usuario.id", target = "usuarioId")
    ReceitaResponse toResponse(Receita receita);

    List<ReceitaResponse> toResponseList(List<Receita> receitas);
}
