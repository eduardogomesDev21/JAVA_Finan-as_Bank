package com.financeflow.backend.service;

import com.financeflow.backend.dto.DespesaRequest;
import com.financeflow.backend.dto.DespesaResponse;
import com.financeflow.backend.entity.Category;
import com.financeflow.backend.entity.CategoryTipo;
import com.financeflow.backend.entity.Despesa;
import com.financeflow.backend.entity.User;
import com.financeflow.backend.exception.BadRequestException;
import com.financeflow.backend.exception.ResourceNotFoundException;
import com.financeflow.backend.mapper.DespesaMapper;
import com.financeflow.backend.repository.CategoryRepository;
import com.financeflow.backend.repository.DespesaRepository;
import com.financeflow.backend.repository.DespesaSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class DespesaService {

    private final DespesaRepository despesaRepository;
    private final CategoryRepository categoryRepository;
    private final AuthService authService;
    private final DespesaMapper despesaMapper;
    private final AuditLogService auditLogService;

    public DespesaService(
            DespesaRepository despesaRepository,
            CategoryRepository categoryRepository,
            AuthService authService,
            DespesaMapper despesaMapper,
            AuditLogService auditLogService
    ) {
        this.despesaRepository = despesaRepository;
        this.categoryRepository = categoryRepository;
        this.authService = authService;
        this.despesaMapper = despesaMapper;
        this.auditLogService = auditLogService;
    }

    public Page<DespesaResponse> getDespesas(
            String search,
            Long categoryId,
            BigDecimal valMin,
            BigDecimal valMax,
            LocalDate start,
            LocalDate end,
            Pageable pageable
    ) {
        User currentUser = authService.getAuthenticatedUser();

        Specification<Despesa> spec = Specification.where(DespesaSpecification.hasUsuarioId(currentUser.getId()))
                .and(DespesaSpecification.hasDescricao(search))
                .and(DespesaSpecification.hasCategoriaId(categoryId))
                .and(DespesaSpecification.hasValorMin(valMin))
                .and(DespesaSpecification.hasValorMax(valMax))
                .and(DespesaSpecification.hasDataBetween(start, end));

        return despesaRepository.findAll(spec, pageable).map(despesaMapper::toResponse);
    }

    public DespesaResponse getDespesaById(Long id) {
        User currentUser = authService.getAuthenticatedUser();
        Despesa despesa = despesaRepository.findByIdAndUsuarioId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Despesa não encontrada ou acesso negado"));
        return despesaMapper.toResponse(despesa);
    }

    @Transactional
    public DespesaResponse createDespesa(DespesaRequest request) {
        User currentUser = authService.getAuthenticatedUser();

        Category category = categoryRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (category.getUser() != null && !category.getUser().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Acesso negado para a categoria informada");
        }

        if (category.getTipo() != CategoryTipo.DESPESA) {
            throw new BadRequestException("A categoria deve ser do tipo DESPESA");
        }

        Despesa despesa = Despesa.builder()
                .descricao(request.getDescricao())
                .valor(request.getValor())
                .data(request.getData())
                .categoria(category)
                .usuario(currentUser)
                .build();

        Despesa saved = despesaRepository.save(despesa);
        auditLogService.log("DESPESA_CREATE", "Despesa criada: " + saved.getDescricao() + ", valor: " + saved.getValor(), currentUser);

        return despesaMapper.toResponse(saved);
    }

    @Transactional
    public DespesaResponse updateDespesa(Long id, DespesaRequest request) {
        User currentUser = authService.getAuthenticatedUser();
        Despesa despesa = despesaRepository.findByIdAndUsuarioId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Despesa não encontrada ou acesso negado"));

        Category category = categoryRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (category.getUser() != null && !category.getUser().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Acesso negado para a categoria informada");
        }

        if (category.getTipo() != CategoryTipo.DESPESA) {
            throw new BadRequestException("A categoria deve ser do tipo DESPESA");
        }

        despesa.setDescricao(request.getDescricao());
        despesa.setValor(request.getValor());
        despesa.setData(request.getData());
        despesa.setCategoria(category);

        Despesa updated = despesaRepository.save(despesa);
        auditLogService.log("DESPESA_UPDATE", "Despesa atualizada id=" + id + ": " + updated.getDescricao(), currentUser);

        return despesaMapper.toResponse(updated);
    }

    @Transactional
    public void deleteDespesa(Long id) {
        User currentUser = authService.getAuthenticatedUser();
        Despesa despesa = despesaRepository.findByIdAndUsuarioId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Despesa não encontrada ou acesso negado"));

        despesaRepository.delete(despesa);
        auditLogService.log("DESPESA_DELETE", "Despesa excluída id=" + id + ": " + despesa.getDescricao(), currentUser);
    }
}
