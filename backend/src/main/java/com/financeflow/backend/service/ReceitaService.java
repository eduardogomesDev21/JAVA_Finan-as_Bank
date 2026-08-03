package com.financeflow.backend.service;

import com.financeflow.backend.dto.ReceitaRequest;
import com.financeflow.backend.dto.ReceitaResponse;
import com.financeflow.backend.entity.Category;
import com.financeflow.backend.entity.CategoryTipo;
import com.financeflow.backend.entity.Receita;
import com.financeflow.backend.entity.User;
import com.financeflow.backend.exception.BadRequestException;
import com.financeflow.backend.exception.ResourceNotFoundException;
import com.financeflow.backend.mapper.ReceitaMapper;
import com.financeflow.backend.repository.CategoryRepository;
import com.financeflow.backend.repository.ReceitaRepository;
import com.financeflow.backend.repository.ReceitaSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class ReceitaService {

    private final ReceitaRepository receitaRepository;
    private final CategoryRepository categoryRepository;
    private final AuthService authService;
    private final ReceitaMapper receitaMapper;
    private final AuditLogService auditLogService;

    public ReceitaService(
            ReceitaRepository receitaRepository,
            CategoryRepository categoryRepository,
            AuthService authService,
            ReceitaMapper receitaMapper,
            AuditLogService auditLogService
    ) {
        this.receitaRepository = receitaRepository;
        this.categoryRepository = categoryRepository;
        this.authService = authService;
        this.receitaMapper = receitaMapper;
        this.auditLogService = auditLogService;
    }

    public Page<ReceitaResponse> getReceitas(
            String search,
            Long categoryId,
            BigDecimal valMin,
            BigDecimal valMax,
            LocalDate start,
            LocalDate end,
            Pageable pageable
    ) {
        User currentUser = authService.getAuthenticatedUser();

        Specification<Receita> spec = Specification.where(ReceitaSpecification.hasUsuarioId(currentUser.getId()))
                .and(ReceitaSpecification.hasDescricao(search))
                .and(ReceitaSpecification.hasCategoriaId(categoryId))
                .and(ReceitaSpecification.hasValorMin(valMin))
                .and(ReceitaSpecification.hasValorMax(valMax))
                .and(ReceitaSpecification.hasDataBetween(start, end));

        return receitaRepository.findAll(spec, pageable).map(receitaMapper::toResponse);
    }

    public ReceitaResponse getReceitaById(Long id) {
        User currentUser = authService.getAuthenticatedUser();
        Receita receita = receitaRepository.findByIdAndUsuarioId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Receita não encontrada ou acesso negado"));
        return receitaMapper.toResponse(receita);
    }

    @Transactional
    public ReceitaResponse createReceita(ReceitaRequest request) {
        User currentUser = authService.getAuthenticatedUser();

        Category category = categoryRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (category.getUser() != null && !category.getUser().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Acesso negado para a categoria informada");
        }

        if (category.getTipo() != CategoryTipo.RECEITA) {
            throw new BadRequestException("A categoria deve ser do tipo RECEITA");
        }

        Receita receita = Receita.builder()
                .descricao(request.getDescricao())
                .valor(request.getValor())
                .data(request.getData())
                .categoria(category)
                .usuario(currentUser)
                .build();

        Receita saved = receitaRepository.save(receita);
        auditLogService.log("RECEITA_CREATE", "Receita criada: " + saved.getDescricao() + ", valor: " + saved.getValor(), currentUser);

        return receitaMapper.toResponse(saved);
    }

    @Transactional
    public ReceitaResponse updateReceita(Long id, ReceitaRequest request) {
        User currentUser = authService.getAuthenticatedUser();
        Receita receita = receitaRepository.findByIdAndUsuarioId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Receita não encontrada ou acesso negado"));

        Category category = categoryRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (category.getUser() != null && !category.getUser().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Acesso negado para a categoria informada");
        }

        if (category.getTipo() != CategoryTipo.RECEITA) {
            throw new BadRequestException("A categoria deve ser do tipo RECEITA");
        }

        receita.setDescricao(request.getDescricao());
        receita.setValor(request.getValor());
        receita.setData(request.getData());
        receita.setCategoria(category);

        Receita updated = receitaRepository.save(receita);
        auditLogService.log("RECEITA_UPDATE", "Receita atualizada id=" + id + ": " + updated.getDescricao(), currentUser);

        return receitaMapper.toResponse(updated);
    }

    @Transactional
    public void deleteReceita(Long id) {
        User currentUser = authService.getAuthenticatedUser();
        Receita receita = receitaRepository.findByIdAndUsuarioId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Receita não encontrada ou acesso negado"));

        receitaRepository.delete(receita);
        auditLogService.log("RECEITA_DELETE", "Receita excluída id=" + id + ": " + receita.getDescricao(), currentUser);
    }
}
