package com.financeflow.backend.mapper;

import com.financeflow.backend.dto.DespesaResponse;
import com.financeflow.backend.entity.Despesa;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DespesaMapper {
    DespesaMapper INSTANCE = Mappers.getMapper(DespesaMapper.class);

    @Mapping(source = "categoria.id", target = "categoriaId")
    @Mapping(source = "categoria.nome", target = "categoriaNome")
    @Mapping(source = "usuario.id", target = "usuarioId")
    DespesaResponse toResponse(Despesa despesa);

    List<DespesaResponse> toResponseList(List<Despesa> despesas);
}
