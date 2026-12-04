package serviceformations.apichatbot.services;

import serviceformations.apichatbot.dto.CategoryDtos.CategoryRequest;
import serviceformations.apichatbot.dto.CategoryDtos.CategoryResponse;

import java.util.List;

public interface ICategoryService {

    List<CategoryResponse> findAll();

    CategoryResponse findById(Long id);

    CategoryResponse create(CategoryRequest request);

    CategoryResponse update(Long id, CategoryRequest request);

    void delete(Long id);
}
