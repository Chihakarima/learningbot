package serviceformations.apichatbot.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import serviceformations.apichatbot.dto.CategoryDtos.CategoryRequest;
import serviceformations.apichatbot.dto.CategoryDtos.CategoryResponse;
import serviceformations.apichatbot.dto.CourseDtos.CourseResponse;
import serviceformations.apichatbot.services.ICategoryService;
import serviceformations.apichatbot.services.ICourseService;

import java.util.List;

@Tag(name = "Catégories")
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final ICategoryService categoryService;
    private final ICourseService courseService;

    @GetMapping
    public List<CategoryResponse> getAll() {
        return categoryService.findAll();
    }

    @GetMapping("/{id}")
    public CategoryResponse getById(@PathVariable Long id) {
        return categoryService.findById(id);
    }

    @GetMapping("/{id}/courses")
    public List<CourseResponse> getCourses(@PathVariable Long id) {
        return courseService.findByCategory(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@Valid @RequestBody CategoryRequest request) {
        return categoryService.create(request);
    }

    @PutMapping("/{id}")
    public CategoryResponse update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return categoryService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        categoryService.delete(id);
    }
}
