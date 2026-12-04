package serviceformations.apichatbot.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import serviceformations.apichatbot.entities.Enrollment;

public final class EnrollmentDtos {

    private EnrollmentDtos() {
    }

    public record EnrollmentRequest(
            @NotNull(message = "L'identifiant de l'utilisateur est obligatoire") Long userId,
            @NotNull(message = "L'identifiant du cours est obligatoire") Long courseId
    ) {
    }

    public record ProgressRequest(
            @NotNull(message = "La progression est obligatoire")
            @DecimalMin(value = "0", message = "La progression doit être comprise entre 0 et 100")
            @DecimalMax(value = "100", message = "La progression doit être comprise entre 0 et 100")
            Double progress
    ) {
    }

    public record EnrollmentResponse(
            Long id,
            Long userId,
            String userName,
            Long courseId,
            String courseTitle,
            Double progress
    ) {
        public static EnrollmentResponse from(Enrollment enrollment) {
            return new EnrollmentResponse(
                    enrollment.getId(),
                    enrollment.getUser().getId(),
                    enrollment.getUser().getName(),
                    enrollment.getCourse().getId(),
                    enrollment.getCourse().getTitle(),
                    enrollment.getProgress());
        }
    }
}
