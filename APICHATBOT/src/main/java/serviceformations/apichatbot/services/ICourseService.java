package serviceformations.apichatbot.services;

import serviceformations.apichatbot.dto.CourseDtos.CourseRequest;
import serviceformations.apichatbot.dto.CourseDtos.CourseResponse;

import java.util.List;

public interface ICourseService {

    List<CourseResponse> findAll();

    CourseResponse findById(Long id);

    List<CourseResponse> search(String keyword);

    List<CourseResponse> findByCategory(Long categoryId);

    CourseResponse create(CourseRequest request);

    CourseResponse update(Long id, CourseRequest request);

    void delete(Long id);
}
