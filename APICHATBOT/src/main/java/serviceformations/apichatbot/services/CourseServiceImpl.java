package serviceformations.apichatbot.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import serviceformations.apichatbot.dto.CourseDtos.CourseRequest;
import serviceformations.apichatbot.dto.CourseDtos.CourseResponse;
import serviceformations.apichatbot.entities.Category;
import serviceformations.apichatbot.entities.Course;
import serviceformations.apichatbot.exception.ResourceNotFoundException;
import serviceformations.apichatbot.repository.CategoryRepository;
import serviceformations.apichatbot.repository.CourseRepository;
import serviceformations.apichatbot.repository.EnrollmentRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseServiceImpl implements ICourseService {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Override
    public List<CourseResponse> findAll() {
        return courseRepository.findAll().stream().map(CourseResponse::from).toList();
    }

    @Override
    public CourseResponse findById(Long id) {
        return CourseResponse.from(getCourse(id));
    }

    @Override
    public List<CourseResponse> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        return courseRepository.search(keyword.trim()).stream().map(CourseResponse::from).toList();
    }

    @Override
    public List<CourseResponse> findByCategory(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Catégorie", categoryId);
        }
        return courseRepository.findByCategoryId(categoryId).stream().map(CourseResponse::from).toList();
    }

    @Override
    @Transactional
    public CourseResponse create(CourseRequest request) {
        Course course = new Course(request.title().trim(), request.description(), resolveCategory(request.categoryId()));
        return CourseResponse.from(courseRepository.save(course));
    }

    @Override
    @Transactional
    public CourseResponse update(Long id, CourseRequest request) {
        Course course = getCourse(id);
        course.setTitle(request.title().trim());
        course.setDescription(request.description());
        course.setCategory(resolveCategory(request.categoryId()));
        return CourseResponse.from(course);
    }

    /** Supprime le cours ainsi que les inscriptions qui y sont rattachées. */
    @Override
    @Transactional
    public void delete(Long id) {
        Course course = getCourse(id);
        enrollmentRepository.deleteByCourseId(id);
        courseRepository.delete(course);
    }

    private Course getCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cours", id));
    }

    private Category resolveCategory(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie", categoryId));
    }
}
