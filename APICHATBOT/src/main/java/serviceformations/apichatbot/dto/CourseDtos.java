package serviceformations.apichatbot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import serviceformations.apichatbot.entities.Course;

public final class CourseDtos {

    private CourseDtos() {
    }

    public record CourseRequest(
            @NotBlank(message = "Le titre est obligatoire")
            @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
            String title,
            @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
            String description,
            /* Facultatif : identifiant de la catégorie du cours. */
            Long categoryId
    ) {
    }

    public record CourseResponse(Long id, String title, String description, Long categoryId, String categoryName) {
        public static CourseResponse from(Course course) {
            var category = course.getCategory();
            return new CourseResponse(
                    course.getId(),
                    course.getTitle(),
                    course.getDescription(),
                    category != null ? category.getId() : null,
                    category != null ? category.getName() : null);
        }
    }
}
