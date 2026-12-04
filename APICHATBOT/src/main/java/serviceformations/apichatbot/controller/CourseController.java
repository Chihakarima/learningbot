package serviceformations.apichatbot.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import serviceformations.apichatbot.dto.CourseDtos.CourseRequest;
import serviceformations.apichatbot.dto.CourseDtos.CourseResponse;
import serviceformations.apichatbot.services.ICourseService;

import java.util.List;

@Tag(name = "Cours")
@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final ICourseService courseService;

    /** Liste les cours, ou les filtre par mot-clé avec ?search=... */
    @GetMapping
    public List<CourseResponse> getAll(@RequestParam(required = false) String search) {
        return search == null ? courseService.findAll() : courseService.search(search);
    }

    @GetMapping("/{id}")
    public CourseResponse getById(@PathVariable Long id) {
        return courseService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse create(@Valid @RequestBody CourseRequest request) {
        return courseService.create(request);
    }

    @PutMapping("/{id}")
    public CourseResponse update(@PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        return courseService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        courseService.delete(id);
    }
}
