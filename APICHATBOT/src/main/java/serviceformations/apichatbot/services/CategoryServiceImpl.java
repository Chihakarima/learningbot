package serviceformations.apichatbot.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import serviceformations.apichatbot.dto.CategoryDtos.CategoryRequest;
import serviceformations.apichatbot.dto.CategoryDtos.CategoryResponse;
import serviceformations.apichatbot.entities.Category;
import serviceformations.apichatbot.exception.ConflictException;
import serviceformations.apichatbot.exception.ResourceNotFoundException;
import serviceformations.apichatbot.repository.CategoryRepository;
import serviceformations.apichatbot.repository.CourseRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements ICategoryService {

    private final CategoryRepository categoryRepository;
    private final CourseRepository courseRepository;

    @Override
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll().stream().map(CategoryResponse::from).toList();
    }

    @Override
    public CategoryResponse findById(Long id) {
        return CategoryResponse.from(getCategory(id));
    }

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        Category category = categoryRepository.save(new Category(request.name().trim()));
        return CategoryResponse.from(category);
    }

    @Override
    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = getCategory(id);
        category.setName(request.name().trim());
        return CategoryResponse.from(category);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Category category = getCategory(id);
        if (courseRepository.existsByCategoryId(id)) {
            throw new ConflictException("Impossible de supprimer la catégorie \"" + category.getName()
                    + "\" : elle contient encore des cours.");
        }
        categoryRepository.delete(category);
    }

    private Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie", id));
    }
}
