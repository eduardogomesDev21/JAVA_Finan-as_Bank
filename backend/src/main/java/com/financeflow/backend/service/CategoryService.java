package com.financeflow.backend.service;

import com.financeflow.backend.dto.CategoryRequest;
import com.financeflow.backend.dto.CategoryResponse;
import com.financeflow.backend.entity.Category;
import com.financeflow.backend.entity.CategoryTipo;
import com.financeflow.backend.entity.User;
import com.financeflow.backend.exception.BadRequestException;
import com.financeflow.backend.exception.ResourceNotFoundException;
import com.financeflow.backend.mapper.CategoryMapper;
import com.financeflow.backend.repository.CategoryRepository;
import com.financeflow.backend.repository.DespesaRepository;
import com.financeflow.backend.repository.ReceitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ReceitaRepository receitaRepository;
    private final DespesaRepository despesaRepository;
    private final AuthService authService;
    private final CategoryMapper categoryMapper;
    private final AuditLogService auditLogService;

    public CategoryService(
            CategoryRepository categoryRepository,
            ReceitaRepository receitaRepository,
            DespesaRepository despesaRepository,
            AuthService authService,
            CategoryMapper categoryMapper,
            AuditLogService auditLogService
    ) {
        this.categoryRepository = categoryRepository;
        this.receitaRepository = receitaRepository;
        this.despesaRepository = despesaRepository;
        this.authService = authService;
        this.categoryMapper = categoryMapper;
        this.auditLogService = auditLogService;
    }

    public List<CategoryResponse> getVisibleCategories() {
        User currentUser = authService.getAuthenticatedUser();
        List<Category> categories = categoryRepository.findAllVisibleToUser(currentUser.getId());
        return categoryMapper.toResponseList(categories);
    }

    public List<CategoryResponse> getVisibleCategoriesByTipo(CategoryTipo tipo) {
        User currentUser = authService.getAuthenticatedUser();
        List<Category> categories = categoryRepository.findAllVisibleToUserAndTipo(currentUser.getId(), tipo);
        return categoryMapper.toResponseList(categories);
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        User currentUser = authService.getAuthenticatedUser();

        if (categoryRepository.existsByNomeAndTipoAndUserOrSystem(request.getNome(), request.getTipo(), currentUser.getId())) {
            throw new BadRequestException("Já existe uma categoria com este nome e tipo!");
        }

        Category category = Category.builder()
                .nome(request.getNome())
                .tipo(request.getTipo())
                .user(currentUser)
                .build();

        Category saved = categoryRepository.save(category);
        auditLogService.log("CATEGORY_CREATE", "Categoria personalizada criada: " + saved.getNome() + " (" + saved.getTipo() + ")", currentUser);

        return categoryMapper.toResponse(saved);
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        User currentUser = authService.getAuthenticatedUser();
        Category category = categoryRepository.findByIdAndUserId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria personalizada não encontrada ou acesso negado. Categorias do sistema não podem ser alteradas."));

        if (categoryRepository.existsByNomeAndTipoAndUserOrSystem(request.getNome(), request.getTipo(), currentUser.getId())
                && !category.getNome().equalsIgnoreCase(request.getNome())) {
            throw new BadRequestException("Já existe outra categoria com este nome e tipo!");
        }

        category.setNome(request.getNome());
        category.setTipo(request.getTipo());
        Category updated = categoryRepository.save(category);

        auditLogService.log("CATEGORY_UPDATE", "Categoria atualizada: " + updated.getNome(), currentUser);
        return categoryMapper.toResponse(updated);
    }

    @Transactional
    public void deleteCategory(Long id) {
        User currentUser = authService.getAuthenticatedUser();
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (category.getUser() == null) {
            throw new BadRequestException("Categorias padrão do sistema não podem ser excluídas.");
        }

        if (!category.getUser().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Acesso negado: Você não pode excluir uma categoria de outro usuário.");
        }

        if (receitaRepository.existsByCategoriaId(id) || despesaRepository.existsByCategoriaId(id)) {
            throw new BadRequestException("Não é possível excluir esta categoria porque ela está vinculada a transações financeiras.");
        }

        categoryRepository.delete(category);
        auditLogService.log("CATEGORY_DELETE", "Categoria excluída: " + category.getNome(), currentUser);
    }
}
